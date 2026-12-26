package util;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import javax.servlet.http.HttpServletResponse;

/**
 * Ayudas comunes que usan varias clases.
 *
 * @author alber
 */
public final class Ayudas {

    /** Gson es seguro para usar desde varios hilos, así que basta con uno para toda la app. */
    public static final Gson GSON = new Gson();

    private static Properties config;

    private Ayudas() {
    }

    /**
     * Lee src/java/config.properties. Al compilar, NetBeans lo copia a
     * WEB-INF/classes, por eso lo buscamos en el classpath y no con una ruta de disco.
     */
    public static synchronized Properties getConfig() {
        if (config == null) {
            Properties p = new Properties();
            try (InputStream in = Ayudas.class.getClassLoader().getResourceAsStream("config.properties")) {
                if (in == null) {
                    throw new IllegalStateException("No se encuentra config.properties en src/java. "
                            + "Cópialo de config.example.properties y rellénalo.");
                }
                p.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo leer config.properties", e);
            }
            config = p;
        }
        return config;
    }

    /** Escribe cualquier objeto como JSON en la respuesta. */
    public static void enviarJson(HttpServletResponse resp, int estadoHttp, Object datos) throws IOException {
        resp.setStatus(estadoHttp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(GSON.toJson(datos));
    }

    /** Respuesta típica de los formularios: {"ok": true/false, "mensaje": "..."} */
    public static Map<String, Object> respuesta(boolean ok, String mensaje) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ok", ok);
        m.put("mensaje", mensaje);
        return m;
    }

    /** Devuelve el texto sin espacios a los lados, o "" si es null. */
    public static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
