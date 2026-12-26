package modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Un usuario registrado en CS_MARKET (una fila de la tabla "usuarios").
 *
 * Es Serializable porque se guarda en la sesión HTTP y Tomcat puede
 * guardar las sesiones en disco al reiniciarse.
 *
 * @author alber
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String nombreUsuario;
    private String email;
    /** Hash de la contraseña. Nunca la contraseña en texto plano. */
    private transient String passwordHash;
    private LocalDateTime fechaRegistro;

    public Usuario() {
    }

    public Usuario(String nombreUsuario, String email, String passwordHash) {
        this.nombreUsuario = nombreUsuario;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
