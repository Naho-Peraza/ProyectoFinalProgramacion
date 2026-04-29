package fitness.vista;

import fitness.controlador.GimnasioControlador;
import fitness.modelo.Usuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Pantalla de Login.
 * Demuestra: SWING, manejo de excepciones en UI.
 */
public class LoginFrame extends JFrame {

    private GimnasioControlador controlador;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblMensaje;

    public LoginFrame(GimnasioControlador controlador) {
        this.controlador = controlador;
        initComponents();
    }

    private void initComponents() {
        setTitle("Fidness Gym — Iniciar Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 320);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(30, 30, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título
        JLabel lblTitulo = new JLabel("FIDNESS GYM", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(255, 165, 0));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblTitulo, gbc);

        JLabel lblSub = new JLabel("Sistema de Gestión de Ejercicios", SwingConstants.CENTER);
        lblSub.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSub.setForeground(Color.LIGHT_GRAY);
        gbc.gridy = 1;
        panel.add(lblSub, gbc);

        // Usuario
        gbc.gridy = 2; gbc.gridwidth = 1; gbc.gridx = 0;
        JLabel lblUser = new JLabel("Usuario:");
        lblUser.setForeground(Color.WHITE);
        panel.add(lblUser, gbc);

        txtUsuario = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtUsuario, gbc);

        // Contraseña
        gbc.gridy = 3; gbc.gridx = 0;
        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setForeground(Color.WHITE);
        panel.add(lblPass, gbc);

        txtPassword = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        // Botón
        btnLogin = new JButton("Ingresar");
        btnLogin.setBackground(new Color(255, 165, 0));
        btnLogin.setForeground(Color.BLACK);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(btnLogin, gbc);

        // Mensaje de error
        lblMensaje = new JLabel("", SwingConstants.CENTER);
        lblMensaje.setForeground(new Color(255, 80, 80));
        gbc.gridy = 5;
        panel.add(lblMensaje, gbc);

        // Hint de usuarios
        JLabel lblHint = new JLabel("Admin: admin/1234 | Cliente: cliente1/pass1", SwingConstants.CENTER);
        lblHint.setFont(new Font("Arial", Font.ITALIC, 10));
        lblHint.setForeground(Color.GRAY);
        gbc.gridy = 6;
        panel.add(lblHint, gbc);

        add(panel);

        // Acción del botón
        btnLogin.addActionListener(e -> intentarLogin());
        txtPassword.addActionListener(e -> intentarLogin());
        txtUsuario.addActionListener(e -> txtPassword.requestFocus());
    }

    private void intentarLogin() {
        lblMensaje.setText("Verificando...");
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        // Multihilo: el login corre en un hilo separado para no bloquear la UI
        new Thread(() -> {
            try {
                Thread.sleep(300); // simula breve proceso
                Usuario u = controlador.login(user, pass);

                SwingUtilities.invokeLater(() -> {
                    lblMensaje.setText("");
                    dispose();
                    new PrincipalFrame(controlador, u).setVisible(true);
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> lblMensaje.setText(ex.getMessage()));
            }
        }).start();
    }}

