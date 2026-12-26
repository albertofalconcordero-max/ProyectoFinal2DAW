package servicio;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import modelo.Skin;

/**
 * Catálogo de skins: datos e imágenes de CSGO-API, precios de Skinport.
 *
 * Para la beta no enseñamos las ~21.000 skins, sino 10 rifles y 10 cuchillos
 * elegidos a mano (las listas de abajo). Para cambiar cuáles salen, basta con
 * cambiar los market_hash_name de las listas: tienen que coincidir EXACTAMENTE
 * con los de CSGO-API y Skinport (mayúsculas, espacios, el ★ de los cuchillos...).
 *
 * Es un "singleton" (una sola instancia para toda la app) para que el catálogo
 * se descargue una vez y se comparta entre todas las peticiones.
 *
 * @author alber
 */
public class ServicioCatalogo {

    private static final String URL_CATALOGO =
            "https://raw.githubusercontent.com/ByMykel/CSGO-API/main/public/api/en/skins_not_grouped.json";

    /** Los 10 rifles de la beta, en el orden "destacadas". */
    private static final List<String> RIFLES = Arrays.asList(
            "AK-47 | Redline (Field-Tested)",
            "AK-47 | Vulcan (Field-Tested)",
            "AK-47 | Asiimov (Field-Tested)",
            "AK-47 | Fire Serpent (Field-Tested)",
            "M4A4 | Howl (Field-Tested)",
            "M4A4 | Asiimov (Field-Tested)",
            "M4A1-S | Hyper Beast (Field-Tested)",
            "M4A1-S | Printstream (Field-Tested)",
            "AWP | Asiimov (Field-Tested)",
            "AWP | Dragon Lore (Field-Tested)");

    /** Los 10 cuchillos de la beta. */
    private static final List<String> CUCHILLOS = Arrays.asList(
            "★ Karambit | Fade (Factory New)",
            "★ Karambit | Doppler (Factory New)",
            "★ Butterfly Knife | Fade (Factory New)",
            "★ M9 Bayonet | Crimson Web (Field-Tested)",
            "★ Bayonet | Tiger Tooth (Factory New)",
            "★ Flip Knife | Marble Fade (Factory New)",
            "★ Talon Knife | Slaughter (Factory New)",
            "★ Skeleton Knife | Case Hardened (Field-Tested)",
            "★ Huntsman Knife | Lore (Field-Tested)",
            "★ Gut Knife | Gamma Doppler (Factory New)");

    private static final ServicioCatalogo INSTANCIA = new ServicioCatalogo();

    private final ServicioSkinport skinport = new ServicioSkinport();
    private final Set<String> buscadas = new HashSet<>();
    /** market_hash_name → datos del catálogo. Se rellena la primera vez que alguien pide skins. */
    private Map<String, Skin> catalogo;

    private ServicioCatalogo() {
        buscadas.addAll(RIFLES);
        buscadas.addAll(CUCHILLOS);
    }

    public static ServicioCatalogo getInstancia() {
        return INSTANCIA;
    }

    /**
     * @param categoria "rifles", "cuchillos" o "todas" (los 20 juntos)
     * @param orden     "asc" (más barata primero), "desc" (más cara primero) o cualquier otra cosa (destacadas)
     */
    public List<Skin> obtenerSkins(String categoria, String orden) throws IOException {
        Map<String, Skin> datos = cargarCatalogo();
        Map<String, ServicioSkinport.Precio> precios = skinport.obtenerPrecios(buscadas);

        List<String> nombres = new ArrayList<>();
        if (!categoria.equals("cuchillos")) {
            nombres.addAll(RIFLES);
        }
        if (!categoria.equals("rifles")) {
            nombres.addAll(CUCHILLOS);
        }

        List<Skin> resultado = new ArrayList<>();
        for (String nombre : nombres) {
            Skin base = datos.get(nombre);
            if (base == null) {
                continue; // el nombre no existe en CSGO-API: revisa la lista
            }
            Skin s = base.copiar();
            ServicioSkinport.Precio p = precios.get(nombre);
            if (p != null) {
                // Si no hay ninguna en venta (min_price null), usamos el precio sugerido
                s.setPrecio(p.minimo != null ? p.minimo : p.sugerido);
                s.setPrecioSugerido(p.sugerido);
                s.setCantidad(p.cantidad);
                s.setUrlSkinport(p.url);
            }
            resultado.add(s);
        }

        // Ordenar por precio. Las que no tienen precio van siempre al final.
        Comparator<Double> porPrecio = "desc".equals(orden)
                ? Comparator.reverseOrder() : Comparator.naturalOrder();
        if ("asc".equals(orden) || "desc".equals(orden)) {
            resultado.sort(Comparator.comparing(Skin::getPrecio, Comparator.nullsLast(porPrecio)));
        }
        return resultado;
    }

    /**
     * Descarga el JSON de CSGO-API (unos 30 MB) y se queda solo con las 20 skins de las listas.
     * synchronized: si llegan dos peticiones a la vez, la segunda espera y no descarga otra vez.
     */
    private synchronized Map<String, Skin> cargarCatalogo() throws IOException {
        if (catalogo != null) {
            return catalogo;
        }
        HttpURLConnection con = (HttpURLConnection) URI.create(URL_CATALOGO).toURL().openConnection();
        con.setConnectTimeout(10_000);
        con.setReadTimeout(60_000);
        if (con.getResponseCode() != 200) {
            throw new IOException("CSGO-API respondió HTTP " + con.getResponseCode());
        }

        Map<String, Skin> encontradas = new HashMap<>();
        try (InputStream in = con.getInputStream();
                JsonReader lector = new JsonReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            lector.beginArray();
            while (lector.hasNext()) {
                JsonObject o = JsonParser.parseReader(lector).getAsJsonObject();
                String nombre = ServicioSkinport.texto(o, "market_hash_name");
                if (nombre != null && buscadas.contains(nombre)) {
                    encontradas.put(nombre, convertir(o, nombre));
                }
            }
            lector.endArray();
        } finally {
            con.disconnect();
        }
        catalogo = encontradas;
        return catalogo;
    }

    /** Pasa un objeto del JSON de CSGO-API a nuestro modelo Skin. */
    private Skin convertir(JsonObject o, String nombre) {
        Skin s = new Skin();
        s.setMarketHashName(nombre);
        s.setNombre(ServicioSkinport.texto(o, "name"));
        s.setArma(subtexto(o, "weapon", "name"));
        s.setPatron(subtexto(o, "pattern", "name"));
        s.setEstado(subtexto(o, "wear", "name"));
        s.setRareza(subtexto(o, "rarity", "name"));
        s.setColorRareza(subtexto(o, "rarity", "color"));
        s.setImagen(ServicioSkinport.texto(o, "image"));
        s.setCategoria(CUCHILLOS.contains(nombre) ? "cuchillos" : "rifles");
        return s;
    }

    /** Lee un campo dentro de un objeto anidado, por ejemplo weapon.name */
    private static String subtexto(JsonObject o, String objeto, String campo) {
        if (!o.has(objeto) || !o.get(objeto).isJsonObject()) {
            return null;
        }
        return ServicioSkinport.texto(o.getAsJsonObject(objeto), campo);
    }
}
