package controlador;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import modelo.Skin;
import servicio.ServicioCatalogo;
import util.Ayudas;

/**
 * GET api/skins?categoria=rifles|cuchillos|todas&orden=destacadas|asc|desc
 * Devuelve la lista de skins en JSON, con su precio de Skinport.
 *
 * Ejemplo: api/skins?categoria=cuchillos&orden=desc  → los 10 cuchillos, del más caro al más barato.
 *
 * @author alber
 */
public class SkinServlet extends HttpServlet {

    private final ServicioCatalogo catalogo = ServicioCatalogo.getInstancia();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String categoria = Ayudas.limpiar(req.getParameter("categoria")).toLowerCase();
        String orden = Ayudas.limpiar(req.getParameter("orden")).toLowerCase();
        if (categoria.isEmpty()) {
            categoria = "todas";
        }
        if (!categoria.equals("rifles") && !categoria.equals("cuchillos") && !categoria.equals("todas")) {
            Ayudas.enviarJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    Ayudas.respuesta(false, "Categoría no válida: usa rifles, cuchillos o todas."));
            return;
        }

        try {
            List<Skin> skins = catalogo.obtenerSkins(categoria, orden);
            Ayudas.enviarJson(resp, HttpServletResponse.SC_OK, skins);
        } catch (IOException e) {
            log("No se pudo cargar el catálogo", e);
            Ayudas.enviarJson(resp, HttpServletResponse.SC_BAD_GATEWAY,
                    Ayudas.respuesta(false, "No se pudo descargar el catálogo de skins. Inténtalo en un momento."));
        }
    }
}
