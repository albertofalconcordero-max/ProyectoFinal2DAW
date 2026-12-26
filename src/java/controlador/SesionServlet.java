package controlador;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.Usuario;
import util.Ayudas;

/**
 * GET api/sesion: dice al JavaScript si hay alguien logueado.
 * Respuesta: {"logueado": true, "usuario": "nombre"} o {"logueado": false}
 * Con esto la página principal decide si enseña o esconde el login.
 *
 * @author alber
 */
public class SesionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession sesion = req.getSession(false); // false: no crear una sesión solo por preguntar
        Usuario u = sesion == null ? null : (Usuario) sesion.getAttribute(LoginServlet.ATRIBUTO_USUARIO);

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("logueado", u != null);
        if (u != null) {
            r.put("usuario", u.getNombreUsuario());
        }
        resp.setHeader("Cache-Control", "no-store");
        Ayudas.enviarJson(resp, HttpServletResponse.SC_OK, r);
    }
}
