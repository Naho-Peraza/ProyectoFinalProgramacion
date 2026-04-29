package fitness;

import fitness.controlador.GimnasioControlador;
import fitness.red.GimnasioServidor;
import fitness.vista.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // 1. Iniciar el servidor en un hilo de fondo
        GimnasioServidor servidor = new GimnasioServidor();
        Thread hiloServidor = new Thread(() -> servidor.iniciar());
        hiloServidor.setDaemon(true); // se cierra cuando cierra la app
        hiloServidor.start();

        // 2. Dar un momento al servidor para arrancar
        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            GimnasioControlador controlador = new GimnasioControlador();
            LoginFrame login = new LoginFrame(controlador);
            login.setVisible(true);
        });
    }
}
