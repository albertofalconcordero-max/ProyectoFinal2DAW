package servicio;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.brotli.dec.BrotliInputStream;

/**
 * Precios actuales desde Skinport: GET /v1/items?app_id=730&currency=EUR
 *
 * Tres cosas a tener en cuenta de esta API:
 *  1. Obliga a mandar la cabecera "Accept-Encoding: br" y responde comprimido
 *     con Brotli. Java no trae descompresor de Brotli, por eso usamos la
 *     librería org.brotli:dec (BrotliInputStream).
 *  2. Devuelve TODOS los objetos de CS2 (decenas de miles) de golpe. Lo leemos
 *     "en streaming" con JsonReader, objeto a objeto, y solo guardamos los que nos interesan.
 *  3. Limita a 8 peticiones cada 5 minutos y sus datos se refrescan cada 5 minutos,
 *     así que guardamos el resultado en memoria (caché) durante 5 minutos.
 *
 * @author alber
 */
public class ServicioSkinport {

    private static final String URL_ITEMS = "https://api.skinport.com/v1/items?app_id=730&currency=EUR";
    private static final long DURACION_CACHE_MS = 5 * 60 * 1000;

    /** Precio de una skin según Skinport. Los campos pueden ser null si no hay ninguna en venta. */
    public static class Precio {
        public final Double minimo;
        public final Double sugerido;
        public final Integer cantidad;
        public final String url;

        Precio(Double minimo, Double sugerido, Integer cantidad, String url) {
            this.minimo = minimo;
            this.sugerido = sugerido;
            this.cantidad = cantidad;
            this.url = url;
        }
    }

    private Map<String, Precio> cache = Collections.emptyMap();
    private long ultimaDescarga = 0;

    /**
     * Devuelve los precios de los market_hash_name pedidos.
     * Si Skinport falla, devolvemos lo último que tuviéramos (o vacío) en vez de romper la página.
     */
    public synchronized Map<String, Precio> obtenerPrecios(Set<String> nombres) {
        long ahora = System.currentTimeMillis();
        if (ahora - ultimaDescarga > DURACION_CACHE_MS) {
            try {
                cache = descargar(nombres);
                ultimaDescarga = ahora;
            } catch (IOException e) {
                System.err.println("[CS_MARKET] Skinport no responde: " + e.getMessage());
                // Esperamos 1 minuto antes de reintentar para no gastar el límite de peticiones
                ultimaDescarga = ahora - DURACION_CACHE_MS + 60_000;
            }
        }
        return cache;
    }

    private Map<String, Precio> descargar(Set<String> nombres) throws IOException {
        HttpURLConnection con = (HttpURLConnection) URI.create(URL_ITEMS).toURL().openConnection();
        con.setRequestProperty("Accept-Encoding", "br");
        con.setRequestProperty("Accept", "application/json");
        con.setRequestProperty("User-Agent", "CS_MARKET-TFG/0.1");
        con.setConnectTimeout(10_000);
        con.setReadTimeout(30_000);

        int codigo = con.getResponseCode();
        if (codigo != 200) {
            throw new IOException("Skinport respondió HTTP " + codigo);
        }

        Map<String, Precio> precios = new HashMap<>();
        try (InputStream crudo = con.getInputStream();
                InputStream datos = "br".equalsIgnoreCase(con.getContentEncoding())
                        ? new BrotliInputStream(crudo) : crudo;
                JsonReader lector = new JsonReader(new InputStreamReader(datos, StandardCharsets.UTF_8))) {

            lector.beginArray();
            while (lector.hasNext()) {
                JsonObject o = JsonParser.parseReader(lector).getAsJsonObject();
                String nombre = texto(o, "market_hash_name");
                if (nombre != null && nombres.contains(nombre)) {
                    Double cantidad = numero(o, "quantity");
                    precios.put(nombre, new Precio(
                            numero(o, "min_price"),
                            numero(o, "suggested_price"),
                            cantidad == null ? null : cantidad.intValue(),
                            texto(o, "item_page")));
                }
            }
            lector.endArray();
        } finally {
            con.disconnect();
        }
        return precios;
    }

    // ---- pequeñas ayudas para leer campos que pueden faltar o ser null ----

    static String texto(JsonObject o, String campo) {
        JsonElement e = o.get(campo);
        return (e == null || e.isJsonNull()) ? null : e.getAsString();
    }

    static Double numero(JsonObject o, String campo) {
        JsonElement e = o.get(campo);
        return (e == null || e.isJsonNull()) ? null : e.getAsDouble();
    }
}
