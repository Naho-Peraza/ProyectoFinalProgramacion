package fitness.red;

import fitness.modelo.*;
import java.sql.*;
import java.util.ArrayList;

/**
 * Clase BaseDatos: maneja la conexión y operaciones con Apache Derby.
 * Demuestra: JDBC, SQL, base de datos embebida.
 *
 * @author Fidness Gym
 */
public class BaseDatos {

    // Derby embebido: crea la BD en la carpeta "fidness_db" del proyecto
    private static final String URL = "jdbc:derby:fidness_db;create=true";
    private Connection conexion;

    /**
     * Constructor: conecta a Derby y crea las tablas si no existen.
     */
    public BaseDatos() {
        try {
            // Cargar el driver de Derby
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
            conexion = DriverManager.getConnection(URL);
            crearTablas();
            System.out.println("[BD] Conexión a Derby exitosa.");
        } catch (Exception e) {
            System.err.println("[BD] Error al conectar: " + e.getMessage());
        }
    }

    /**
     * Crea las tablas USUARIOS y RUTINAS si no existen todavía.
     */
    private void crearTablas() throws SQLException {
        Statement st = conexion.createStatement();

        // Tabla de usuarios
        try {
            st.execute(
                "CREATE TABLE USUARIOS (" +
                "  ID       INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY," +
                "  USERNAME VARCHAR(50) NOT NULL UNIQUE," +
                "  PASSWORD VARCHAR(50) NOT NULL," +
                "  ROL      VARCHAR(20) NOT NULL," +
                "  PRIMARY KEY (ID)" +
                ")"
            );
            System.out.println("[BD] Tabla USUARIOS creada.");
            // Insertar usuarios por defecto
            insertarUsuarioSiNoExiste("admin",   "1234",  "admin");
            insertarUsuarioSiNoExiste("cliente1","pass1", "cliente");
            insertarUsuarioSiNoExiste("cliente2","pass2", "cliente");
        } catch (SQLException e) {
            // La tabla ya existe — no es un error real
            if (!e.getSQLState().equals("X0Y32")) throw e;
        }

        // Tabla de rutinas
        try {
            st.execute(
                "CREATE TABLE RUTINAS (" +
                "  ID       INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY," +
                "  NOMBRE   VARCHAR(100) NOT NULL," +
                "  USERNAME VARCHAR(50) NOT NULL," +
                "  PRIMARY KEY (ID)" +
                ")"
            );
            System.out.println("[BD] Tabla RUTINAS creada.");
        } catch (SQLException e) {
            if (!e.getSQLState().equals("X0Y32")) throw e;
        }

        st.close();
    }

    // ──────────────────────────────────────────────────────────────
    // OPERACIONES DE USUARIOS
    // ──────────────────────────────────────────────────────────────

    /**
     * Inserta un usuario solo si el username no existe aún.
     */
    public void insertarUsuarioSiNoExiste(String username, String password, String rol) {
        try {
            PreparedStatement ps = conexion.prepareStatement(
                "SELECT COUNT(*) FROM USUARIOS WHERE USERNAME = ?"
            );
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            rs.next();
            if (rs.getInt(1) == 0) {
                PreparedStatement ins = conexion.prepareStatement(
                    "INSERT INTO USUARIOS (USERNAME, PASSWORD, ROL) VALUES (?, ?, ?)"
                );
                ins.setString(1, username);
                ins.setString(2, password);
                ins.setString(3, rol);
                ins.executeUpdate();
                ins.close();
                System.out.println("[BD] Usuario insertado: " + username);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.err.println("[BD] Error al insertar usuario: " + e.getMessage());
        }
    }

    /**
     * Autentica un usuario contra la base de datos.
     * Retorna el Usuario si es válido, null si no existe.
     */
    public Usuario autenticar(String username, String password) throws Exception {
        if (username == null || username.isEmpty())
            throw new Exception("Ingrese un nombre de usuario.");
        if (password == null || password.isEmpty())
            throw new Exception("Ingrese una contraseña.");

        PreparedStatement ps = conexion.prepareStatement(
            "SELECT USERNAME, PASSWORD, ROL FROM USUARIOS WHERE USERNAME = ? AND PASSWORD = ?"
        );
        ps.setString(1, username);
        ps.setString(2, password);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            Usuario u = new Usuario(rs.getString("USERNAME"), rs.getString("PASSWORD"), rs.getString("ROL"));
            rs.close();
            ps.close();
            return u;
        }
        rs.close();
        ps.close();
        throw new Exception("Usuario o contraseña incorrectos.");
    }

    /**
     * Retorna todos los usuarios registrados.
     */
    public ArrayList<Usuario> obtenerUsuarios() {
        ArrayList<Usuario> lista = new ArrayList<>();
        try {
            Statement st = conexion.createStatement();
            ResultSet rs = st.executeQuery("SELECT USERNAME, PASSWORD, ROL FROM USUARIOS");
            while (rs.next()) {
                lista.add(new Usuario(rs.getString("USERNAME"), rs.getString("PASSWORD"), rs.getString("ROL")));
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            System.err.println("[BD] Error al obtener usuarios: " + e.getMessage());
        }
        return lista;
    }

    // ──────────────────────────────────────────────────────────────
    // OPERACIONES DE RUTINAS
    // ──────────────────────────────────────────────────────────────

    /**
     * Guarda una rutina en la base de datos asociada a un usuario.
     */
    public void guardarRutina(Rutina rutina, String username) {
        try {
            // Verificar si ya existe
            PreparedStatement check = conexion.prepareStatement(
                "SELECT COUNT(*) FROM RUTINAS WHERE NOMBRE = ? AND USERNAME = ?"
            );
            check.setString(1, rutina.getNombre());
            check.setString(2, username);
            ResultSet rs = check.executeQuery();
            rs.next();
            int existe = rs.getInt(1);
            rs.close();
            check.close();

            if (existe == 0) {
                PreparedStatement ps = conexion.prepareStatement(
                    "INSERT INTO RUTINAS (NOMBRE, USERNAME) VALUES (?, ?)"
                );
                ps.setString(1, rutina.getNombre());
                ps.setString(2, username);
                ps.executeUpdate();
                ps.close();
                System.out.println("[BD] Rutina guardada: " + rutina.getNombre());
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al guardar rutina: " + e.getMessage());
        }
    }

    /**
     * Elimina una rutina de la base de datos.
     */
    public void eliminarRutina(String nombreRutina, String username) {
        try {
            PreparedStatement ps = conexion.prepareStatement(
                "DELETE FROM RUTINAS WHERE NOMBRE = ? AND USERNAME = ?"
            );
            ps.setString(1, nombreRutina);
            ps.setString(2, username);
            ps.executeUpdate();
            ps.close();
            System.out.println("[BD] Rutina eliminada: " + nombreRutina);
        } catch (SQLException e) {
            System.err.println("[BD] Error al eliminar rutina: " + e.getMessage());
        }
    }

    /**
     * Retorna los nombres de todas las rutinas guardadas en BD.
     */
    public ArrayList<String> obtenerNombresRutinas() {
        ArrayList<String> nombres = new ArrayList<>();
        try {
            Statement st = conexion.createStatement();
            ResultSet rs = st.executeQuery("SELECT NOMBRE FROM RUTINAS");
            while (rs.next()) {
                nombres.add(rs.getString("NOMBRE"));
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            System.err.println("[BD] Error al obtener rutinas: " + e.getMessage());
        }
        return nombres;
    }

    /**
     * Cierra la conexión a Derby correctamente.
     */
    public void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                // Apagar Derby embebido limpiamente
                try {
                    DriverManager.getConnection("jdbc:derby:;shutdown=true");
                } catch (SQLException se) {
                    // Derby siempre lanza excepción al apagarse — es normal
                }
                System.out.println("[BD] Conexión cerrada.");
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al cerrar: " + e.getMessage());
        }
    }
}
