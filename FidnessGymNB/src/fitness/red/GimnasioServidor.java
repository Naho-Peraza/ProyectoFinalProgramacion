package fitness.red;

import fitness.controlador.GimnasioControlador;
import java.io.*;
import java.net.*;

/**
 * GimnasioServidor: Servidor TCP que escucha peticiones del cliente.
 * Demuestra: Sockets, Hilos, arquitectura Cliente-Servidor.
 *
 * Protocolo de comunicación (texto plano):
 *   Petición  → "COMANDO|param1|param2"
 *   Respuesta → "OK|datos" o "ERROR|mensaje"
 *
 * Comandos disponibles:
 *   LOGIN|username|password      → autentica un usuario
 *   GET_EJERCICIOS|filtro        → lista ejercicios
 *   GET_RUTINAS                  → lista rutinas guardadas
 *   GUARDAR_RUTINA|nombre|user   → guarda una rutina
 *   ELIMINAR_RUTINA|nombre|user  → elimina una rutina
 *   PING                         → verifica que el servidor está vivo
 *
 * @author Fidness Gym
 */
public class GimnasioServidor {

    public static final int PUERTO = 9090;
    private ServerSocket serverSocket;
    private GimnasioControlador controlador;
    private boolean activo;

    /**
     * Constructor: inicializa el controlador y la base de datos.
     */
    public GimnasioServidor() {
        this.controlador = new GimnasioControlador();
        this.activo = true;
    }

    /**
     * Inicia el servidor y espera conexiones en un loop.
     * Cada cliente se atiende en su propio hilo.
     */
    public void iniciar() {
        try {
            serverSocket = new ServerSocket(PUERTO);
            System.out.println("╔══════════════════════════════════════╗");
            System.out.println("║     FIDNESS GYM — SERVIDOR ACTIVO    ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  Puerto: " + PUERTO + "                         ║");
            System.out.println("║  Esperando conexiones...             ║");
            System.out.println("╚══════════════════════════════════════╝");

            while (activo) {
                Socket clienteSocket = serverSocket.accept();
                System.out.println("[Servidor] Cliente conectado: " + clienteSocket.getInetAddress());

                // Cada cliente se maneja en un hilo separado (concurrencia)
                Thread hiloCliente = new Thread(new ManejadorCliente(clienteSocket, controlador));
                hiloCliente.setDaemon(true);
                hiloCliente.start();
            }
        } catch (IOException e) {
            if (activo) {
                System.err.println("[Servidor] Error: " + e.getMessage());
            }
        }
    }

    /**
     * Detiene el servidor limpiamente.
     */
    public void detener() {
        activo = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            System.err.println("[Servidor] Error al detener: " + e.getMessage());
        }
    }

    /**
     * Punto de entrada — ejecuta solo el servidor.
     */
    public static void main(String[] args) {
        GimnasioServidor servidor = new GimnasioServidor();
        servidor.iniciar();
    }
}
