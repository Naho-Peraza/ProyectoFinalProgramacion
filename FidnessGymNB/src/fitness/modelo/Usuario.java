package fitness.modelo;

import java.io.Serializable;

/**
 * Representa un usuario del sistema con rol (admin o cliente).
 */
public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private String rol; // "admin" o "cliente"

    public Usuario(String username, String password, String rol) {
        if (username == null || username.isEmpty())
            throw new IllegalArgumentException("El usuario no puede estar vacío.");
        if (password == null || password.isEmpty())
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        this.username = username;
        this.password = password;
        this.rol = rol;
    }

    public boolean autenticar(String user, String pass) {
        return this.username.equals(user) && this.password.equals(pass);
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRol() { return rol; }

    @Override
    public String toString() { return username + " (" + rol + ")"; }
}

/**
 *
 * @author nahop
 */
