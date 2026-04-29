package fitness.red;

import fitness.modelo.*;
import java.io.*;
import java.net.*;
import java.util.ArrayList;

/**
 * GimnasioCliente: cliente TCP que se comunica con el servidor.
 * La vista usa esta clase para todas las operaciones — nunca habla
 * directo con la base de datos.
 *
 * Demuestra: Sockets, comunicación Cliente-Servidor, separación de capas.
 *
 * @author Fidness Gym
 */
public class GimnasioCliente {

    private static final String HOST = "localhost";
    private static final int    PUERTO = GimnasioServidor.PUERTO;

    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter    salida;
    private boolean conectado = false;

    /**
     * Intenta conectarse al servidor.
     * @throws Exception si el servidor no está disponible.
     */
    public void conectar() throws Exception {
        try {
            socket  = new Socket(HOST, PUERTO);
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            salida  = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            conectado = true;
            System.out.println("[Cliente] Conectado al servidor " + HOST + ":" + PUERTO);
        } catch (IOException e) {
            throw new Exception("No se pudo conectar al servidor. ¿Está ejecutando GimnasioServidor?");
        }
    }

    /**
     * Cierra la conexión con el servidor.
     */
    public void desconectar() {
        try {
            if (socket != null) socket.close();
            conectado = false;
        } catch (IOException ignored) {}
    }

    /**
     * Envía un comando y devuelve la respuesta del servidor.
     */
    private String enviar(String comando) throws Exception {
        if (!conectado) throw new Exception("No hay conexión con el servidor.");
        salida.println(comando);
        String respuesta = entrada.readLine();
        if (respuesta == null) throw new Exception("Servidor desconectado.");
        return respuesta;
    }

    /**
     * Verifica si el servidor está activo.
     */
    public boolean ping() {
        try {
            String r = enviar("PING");
            return r.startsWith("OK");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Autentica al usuario contra el servidor.
     * @return Usuario autenticado.
     * @throws Exception si las credenciales son incorrectas.
     */
    public Usuario login(String username, String password) throws Exception {
        String respuesta = enviar("LOGIN|" + username + "|" + password);
        if (respuesta.startsWith("ERROR")) {
            throw new Exception(respuesta.substring(6));
        }
        // OK|username|rol
        String[] partes = respuesta.split("\\|");
        return new Usuario(partes[1], password, partes[2]);
    }

    /**
     * Obtiene la lista de ejercicios filtrada por tipo muscular.
     * @param filtro "Todos", "Pierna", "Brazo", "Espalda" o "Pecho"
     */
    public ArrayList<Ejercicio> getEjercicios(String filtro) throws Exception {
        String respuesta = enviar("GET_EJERCICIOS|" + filtro);
        ArrayList<Ejercicio> lista = new ArrayList<>();

        if (respuesta.startsWith("ERROR")) return lista;

        String[] partes = respuesta.split("\\|");
        // partes[0] = "OK", partes[1..n] = ejercicios
        for (int i = 1; i < partes.length; i++) {
            String[] campos = partes[i].split("~", -1);
            if (campos.length < 6) continue;
            String nombre       = campos[0];
            String tipo         = campos[1];
            int    series       = Integer.parseInt(campos[2]);
            int    reps         = Integer.parseInt(campos[3]);
            String descripcion  = campos[4];
            String instrucciones = campos[5].replace("\\n", "\n");

            Ejercicio e = crearEjercicio(tipo, nombre, descripcion, instrucciones, series, reps);
            if (e != null) lista.add(e);
        }
        return lista;
    }

    /**
     * Obtiene la lista de rutinas desde el servidor.
     */
    public ArrayList<Rutina> getRutinas() throws Exception {
        String respuesta = enviar("GET_RUTINAS");
        ArrayList<Rutina> lista = new ArrayList<>();
        if (respuesta.startsWith("ERROR")) return lista;

        String[] partes = respuesta.split("\\|");
        for (int i = 1; i < partes.length; i++) {
            String[] campos = partes[i].split("~");
            if (campos.length >= 1) {
                lista.add(new Rutina(campos[0]));
            }
        }
        return lista;
    }

    /**
     * Envía al servidor la orden de guardar una rutina.
     */
    public void guardarRutina(String nombreRutina, String username) throws Exception {
        String respuesta = enviar("GUARDAR_RUTINA|" + nombreRutina + "|" + username);
        if (respuesta.startsWith("ERROR")) {
            throw new Exception(respuesta.substring(6));
        }
    }

    /**
     * Envía al servidor la orden de eliminar una rutina.
     */
    public void eliminarRutina(String nombreRutina) throws Exception {
        String respuesta = enviar("ELIMINAR_RUTINA|" + nombreRutina);
        if (respuesta.startsWith("ERROR")) {
            throw new Exception(respuesta.substring(6));
        }
    }

    /**
     * Fábrica de ejercicios según el tipo muscular recibido del servidor.
     */
    private Ejercicio crearEjercicio(String tipo, String nombre, String desc, String inst, int series, int reps) {
        switch (tipo) {
            case "Pierna":  return new fitness.modelo.EjercicioPierna(nombre, desc, inst, series, reps);
            case "Brazo":   return new fitness.modelo.EjercicioBrazo(nombre, desc, inst, series, reps);
            case "Espalda": return new fitness.modelo.EjercicioEspalda(nombre, desc, inst, series, reps);
            case "Pecho":   return new fitness.modelo.EjercicioPecho(nombre, desc, inst, series, reps);
            default:        return null;
        }
    }

    public boolean isConectado() { return conectado; }
}
