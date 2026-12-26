package controlador;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import util.Ayudas;

/**
 * POST api/logout: cierra la sesión.
 * Es POST y no GET para que un simple enlace o imagen de otra web no te pueda desloguear.
 *
 * @author alber
 */
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        Ayudas.enviarJson(resp, HttpServletResponse.SC_OK, Ayudas.respuesta(true, "Sesión cerrada."));
    }
}
