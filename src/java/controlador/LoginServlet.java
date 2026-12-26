package controlador;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.Usuario;
import servicio.ServicioUsuarios;
import util.Ayudas;

/**
 * POST api/login  (campos: usuario —nombre o email—, password)
 * Si es correcto guarda el usuario en la sesión HTTP.
 *
 * @author alber
 */
public class LoginServlet extends HttpServlet {

    /** Nombre del atributo de sesión donde guardamos el usuario logueado. */
    public static final String ATRIBUTO_USUARIO = "usuario";

    private final ServicioUsuarios servicio = new ServicioUsuarios();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String usuario = Ayudas.limpiar(req.getParameter("usuario"));
        String pass = req.getParameter("password") == null ? "" : req.getParameter("password");

        try {
            Usuario u = servicio.login(usuario, pass);
            if (u == null) {
                Ayudas.enviarJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                        Ayudas.respuesta(false, "Usuario o contraseña incorrectos."));
                return;
            }
            iniciarSesion(req, u);
            Map<String, Object> r = Ayudas.respuesta(true, "¡Hola de nuevo, " + u.getNombreUsuario() + "!");
            r.put("usuario", u.getNombreUsuario());
            Ayudas.enviarJson(resp, HttpServletResponse.SC_OK, r);
        } catch (SQLException | IllegalStateException e) {
            log("Error en el login", e);
            Ayudas.enviarJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    Ayudas.respuesta(false, "No se pudo conectar con la base de datos."));
        }
    }

    /**
     * Tiramos la sesión anterior y creamos una nueva antes de guardar el usuario.
     * Así nadie puede "colar" un id de sesión antiguo (ataque de fijación de sesión).
     */
    static void iniciarSesion(HttpServletRequest req, Usuario u) {
        HttpSession vieja = req.getSession(false);
        if (vieja != null) {
            vieja.invalidate();
        }
        HttpSession nueva = req.getSession(true);
        nueva.setAttribute(ATRIBUTO_USUARIO, u);
    }
}
