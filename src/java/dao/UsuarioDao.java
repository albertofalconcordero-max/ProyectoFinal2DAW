package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import modelo.Usuario;

/**
 * Acceso a la tabla "usuarios".
 *
 * Siempre con PreparedStatement y "?": el valor que escribe el usuario nunca
 * se pega dentro del SQL, así no hay inyección SQL.
 *
 * @author alber
 */
public class UsuarioDao {

    private static final String COLUMNAS = "id, nombre_usuario, email, password_hash, fecha_registro";

    /** Busca por nombre de usuario o por email (el login acepta los dos). */
    public Usuario buscarPorNombreOEmail(String texto) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM usuarios WHERE nombre_usuario = ? OR email = ?";
        try (Connection con = Conexion.getConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, texto);
            ps.setString(2, texto);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerFila(rs) : null;
            }
        }
    }

    public boolean existeNombre(String nombreUsuario) throws SQLException {
        return existe("SELECT 1 FROM usuarios WHERE nombre_usuario = ?", nombreUsuario);
    }

    public boolean existeEmail(String email) throws SQLException {
        return existe("SELECT 1 FROM usuarios WHERE email = ?", email);
    }

    /** Inserta el usuario y le pone el id que ha generado MySQL (AUTO_INCREMENT). */
    public void insertar(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre_usuario, email, password_hash) VALUES (?, ?, ?)";
        try (Connection con = Conexion.getConexion();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombreUsuario());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPasswordHash());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    u.setId(claves.getInt(1));
                }
            }
        }
    }

    private boolean existe(String sql, String valor) throws SQLException {
        try (Connection con = Conexion.getConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Usuario leerFila(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombreUsuario(rs.getString("nombre_usuario"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        Timestamp fecha = rs.getTimestamp("fecha_registro");
        if (fecha != null) {
            u.setFechaRegistro(fecha.toLocalDateTime());
        }
        return u;
    }
}
