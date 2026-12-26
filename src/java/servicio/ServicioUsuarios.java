package servicio;

import dao.UsuarioDao;
import java.sql.SQLException;
import java.util.regex.Pattern;
import modelo.Usuario;
import util.Contrasenas;

/**
 * Lógica de registro y login. El servlet solo recoge los datos del formulario
 * y llama aquí; aquí se valida, se calcula el hash y se habla con el DAO.
 *
 * @author alber
 */
public class ServicioUsuarios {

    /** 3 a 30 caracteres: letras, números, guion bajo, punto o guion. */
    private static final Pattern NOMBRE_VALIDO = Pattern.compile("^[A-Za-z0-9_.-]{3,30}$");
    /** Comprobación sencilla de email (algo@algo.algo). */
    private static final Pattern EMAIL_VALIDO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int MIN_CONTRASENA = 8;

    private final UsuarioDao dao = new UsuarioDao();

    /**
     * Error de validación con un mensaje que se puede enseñar al usuario tal cual.
     */
    public static class ErrorValidacion extends Exception {
        public ErrorValidacion(String mensaje) {
            super(mensaje);
        }
    }

    public Usuario registrar(String nombre, String email, String contrasena, String repetir)
            throws ErrorValidacion, SQLException {
        email = email.toLowerCase();

        // 1) Validar en el servidor aunque el HTML ya valide: el navegador se puede saltar.
        if (!NOMBRE_VALIDO.matcher(nombre).matches()) {
            throw new ErrorValidacion("El usuario debe tener de 3 a 30 caracteres (letras, números, _ . -).");
        }
        if (email.length() > 100 || !EMAIL_VALIDO.matcher(email).matches()) {
            throw new ErrorValidacion("El email no es válido.");
        }
        if (contrasena.length() < MIN_CONTRASENA) {
            throw new ErrorValidacion("La contraseña debe tener al menos " + MIN_CONTRASENA + " caracteres.");
        }
        if (!contrasena.equals(repetir)) {
            throw new ErrorValidacion("Las contraseñas no coinciden.");
        }
        if (dao.existeNombre(nombre)) {
            throw new ErrorValidacion("Ese nombre de usuario ya está cogido.");
        }
        if (dao.existeEmail(email)) {
            throw new ErrorValidacion("Ya hay una cuenta con ese email.");
        }

        // 2) Guardar solo el hash, nunca la contraseña.
        Usuario u = new Usuario(nombre, email, Contrasenas.generarHash(contrasena));
        dao.insertar(u);
        return u;
    }

    /**
     * Devuelve el usuario si el login es correcto, o null si no.
     * No decimos si falló el usuario o la contraseña, para no dar pistas.
     */
    public Usuario login(String usuarioOEmail, String contrasena) throws SQLException {
        if (usuarioOEmail.isEmpty() || contrasena.isEmpty()) {
            return null;
        }
        Usuario u = dao.buscarPorNombreOEmail(usuarioOEmail.contains("@") ? usuarioOEmail.toLowerCase() : usuarioOEmail);
        if (u == null || !Contrasenas.comprobar(contrasena, u.getPasswordHash())) {
            return null;
        }
        u.setPasswordHash(null); // ya no hace falta y así no viaja a la sesión
        return u;
    }
}
