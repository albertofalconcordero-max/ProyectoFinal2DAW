package controlador;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import modelo.Usuario;
import servicio.ServicioUsuarios;
import util.Ayudas;

/**
 * POST api/registro  (campos: usuario, email, password, password2)
 * Crea la cuenta y deja al usuario ya logueado.
 * Responde JSON: {"ok": true, "mensaje": "...", "usuario": "nombre"}
 *
 * @author alber
 */
public class RegistroServlet extends HttpServlet {

    private final ServicioUsuarios servicio = new ServicioUsuarios();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8"); // para que lleguen bien tildes y ñ
        String nombre = Ayudas.limpiar(req.getParameter("usuario"));
        String email = Ayudas.limpiar(req.getParameter("email"));
        String pass = req.getParameter("password") == null ? "" : req.getParameter("password");
        String pass2 = req.getParameter("password2") == null ? "" : req.getParameter("password2");

        try {
            Usuario u = servicio.registrar(nombre, email, pass, pass2);
            u.setPasswordHash(null);
            LoginServlet.iniciarSesion(req, u);
            Map<String, Object> r = Ayudas.respuesta(true, "Cuenta creada. ¡Bienvenido, " + u.getNombreUsuario() + "!");
            r.put("usuario", u.getNombreUsuario());
            Ayudas.enviarJson(resp, HttpServletResponse.SC_CREATED, r);
        } catch (ServicioUsuarios.ErrorValidacion e) {
            Ayudas.enviarJson(resp, HttpServletResponse.SC_BAD_REQUEST, Ayudas.respuesta(false, e.getMessage()));
        } catch (SQLException | IllegalStateException e) {
            log("Error en el registro", e);
            Ayudas.enviarJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Ayudas.respuesta(false, "No se pudo conectar con la base de datos."));
        }
    }
}
