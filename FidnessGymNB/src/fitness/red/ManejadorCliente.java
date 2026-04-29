package fitness.red;

import fitness.controlador.GimnasioControlador;
import fitness.modelo.*;
import java.io.*;
import java.net.*;
import java.util.ArrayList;

/**
 * ManejadorCliente: hilo que atiende a un cliente conectado al servidor.
 * Procesa los comandos recibidos y envía respuestas.
 *
 * @author Fidness Gym
 */
public class ManejadorCliente implements Runnable {

    private Socket socket;
    private GimnasioControlador controlador;

    public ManejadorCliente(Socket socket, GimnasioControlador controlador) {
        this.socket = socket;
        this.controlador = controlador;
    }

    @Override
    public void run() {
        try (
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            PrintWriter salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)
        ) {
            String linea;
            while ((linea = entrada.readLine()) != null) {
                String[] partes = linea.split("\\|", -1);
                String comando = partes[0].toUpperCase();
                String respuesta = procesarComando(comando, partes);
                salida.println(respuesta);
            }
        } catch (IOException e) {
            System.err.println("[Servidor] Cliente desconectado: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
            System.out.println("[Servidor] Conexión cerrada.");
        }
    }

    /**
     * Procesa el comando recibido y retorna la respuesta.
     */
    private String procesarComando(String comando, String[] partes) {
        try {
            switch (comando) {

                case "PING":
                    return "OK|Servidor activo";

                case "LOGIN": {
                    // LOGIN|username|password
                    if (partes.length < 3) return "ERROR|Faltan parámetros";
                    String user = partes[1];
                    String pass = partes[2];
                    Usuario u = controlador.login(user, pass);
                    return "OK|" + u.getUsername() + "|" + u.getRol();
                }

                case "GET_EJERCICIOS": {
                    // GET_EJERCICIOS|filtro
                    String filtro = partes.length >= 2 ? partes[1] : "Todos";
                    ArrayList<Ejercicio> lista = controlador.filtrarPorTipo(filtro);
                    StringBuilder sb = new StringBuilder("OK");
                    for (Ejercicio e : lista) {
                        // nombre~tipo~series~reps~descripcion~instrucciones
                        sb.append("|")
                          .append(e.getNombre()).append("~")
                          .append(e.getTipoMuscular()).append("~")
                          .append(e.getSeries()).append("~")
                          .append(e.getRepeticiones()).append("~")
                          .append(e.getDescripcion()).append("~")
                          .append(e.getInstrucciones().replace("\n", "\\n"));
                    }
                    return sb.toString();
                }

                case "GET_RUTINAS": {
                    // GET_RUTINAS
                    ArrayList<Rutina> lista = controlador.getRutinas();
                    StringBuilder sb = new StringBuilder("OK");
                    for (Rutina r : lista) {
                        sb.append("|").append(r.getNombre())
                          .append("~").append(r.getEjercicios().size());
                    }
                    return sb.toString();
                }

                case "GUARDAR_RUTINA": {
                    // GUARDAR_RUTINA|nombreRutina|username
                    if (partes.length < 3) return "ERROR|Faltan parámetros";
                    Rutina r = new Rutina(partes[1]);
                    controlador.agregarRutina(r);
                    return "OK|Rutina guardada correctamente";
                }

                case "ELIMINAR_RUTINA": {
                    // ELIMINAR_RUTINA|nombreRutina
                    if (partes.length < 2) return "ERROR|Faltan parámetros";
                    String nombre = partes[1];
                    for (Rutina r : controlador.getRutinas()) {
                        if (r.getNombre().equals(nombre)) {
                            controlador.eliminarRutina(r);
                            return "OK|Rutina eliminada";
                        }
                    }
                    return "ERROR|Rutina no encontrada";
                }

                default:
                    return "ERROR|Comando desconocido: " + comando;
            }
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();
        }
    }
}
