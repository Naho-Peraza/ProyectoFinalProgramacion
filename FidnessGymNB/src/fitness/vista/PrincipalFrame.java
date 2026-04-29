package fitness.vista;

import fitness.controlador.GimnasioControlador;
import fitness.modelo.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

/**
 * Ventana principal de la aplicación.
 * Demuestra: SWING completo, JTable, JTabbedPane, polimorfismo en UI.
 */
public class PrincipalFrame extends JFrame {

    private GimnasioControlador controlador;
    private Usuario usuarioActual;

    // Componentes de ejercicios
    private JTable tablaEjercicios;
    private DefaultTableModel modeloTablaEjer;
    private JComboBox<String> cmbFiltro;
    private JTextArea txtDetalleEjer;

    // Componentes de rutina
    private JList<Rutina> listaRutinas;
    private DefaultListModel<Rutina> modeloRutinas;
    private JList<Ejercicio> listaEjerciciosRutina;
    private DefaultListModel<Ejercicio> modeloEjerciciosRutina;
    private JTextArea txtExportRutina;

    // Componentes de admin
    private JComboBox<String> cmbTipoNuevo;

    public PrincipalFrame(GimnasioControlador controlador, Usuario usuario) {
        this.controlador = controlador;
        this.usuarioActual = usuario;
        initComponents();
    }

    private void initComponents() {
        setTitle("Fidness Gym — Bienvenido: " + usuarioActual.getUsername() + " (" + usuarioActual.getRol() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 600);
        setLocationRelativeTo(null);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 30, 30));
        header.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JLabel lblTitulo = new JLabel("FIDNESS GYM");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(255, 165, 0));
        header.add(lblTitulo, BorderLayout.WEST);

        JButton btnLogout = new JButton("Cerrar Sesión");
        btnLogout.setBackground(new Color(200, 50, 50));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.addActionListener(e -> {
            controlador.logout();
            dispose();
            new LoginFrame(controlador).setVisible(true);
        });
        header.add(btnLogout, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));
        tabs.addTab("Ejercicios", crearPanelEjercicios());
        tabs.addTab("Mi Rutina", crearPanelRutina());
        if ("admin".equals(usuarioActual.getRol())) {
            tabs.addTab("Administrar", crearPanelAdmin());
        }
        add(tabs, BorderLayout.CENTER);
    }

    // ─── PANEL EJERCICIOS ───────────────────────────────────────────
    private JPanel crearPanelEjercicios() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filtro por tipo
        JPanel panelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltro.add(new JLabel("Filtrar por grupo muscular:"));
        cmbFiltro = new JComboBox<>(new String[]{"Todos", "Pierna", "Brazo", "Espalda", "Pecho"});
        cmbFiltro.addActionListener(e -> actualizarTablaEjercicios());
        panelFiltro.add(cmbFiltro);
        panel.add(panelFiltro, BorderLayout.NORTH);

        // Tabla
        String[] cols = {"Nombre", "Grupo Muscular", "Series", "Reps"};
        modeloTablaEjer = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaEjercicios = new JTable(modeloTablaEjer);
        tablaEjercicios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEjercicios.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tablaEjercicios.setRowHeight(22);

        tablaEjercicios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarDetalleEjercicio();
        });

        JScrollPane scrollTabla = new JScrollPane(tablaEjercicios);
        scrollTabla.setPreferredSize(new Dimension(500, 300));

        // Detalle
        txtDetalleEjer = new JTextArea();
        txtDetalleEjer.setEditable(false);
        txtDetalleEjer.setFont(new Font("Arial", Font.PLAIN, 13));
        txtDetalleEjer.setBorder(BorderFactory.createTitledBorder("Detalle del ejercicio"));
        txtDetalleEjer.setLineWrap(true);
        txtDetalleEjer.setWrapStyleWord(true);
        JScrollPane scrollDetalle = new JScrollPane(txtDetalleEjer);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollTabla, scrollDetalle);
        split.setDividerLocation(450);
        panel.add(split, BorderLayout.CENTER);

        // Botón agregar a rutina
        JButton btnAgregar = new JButton("➕ Agregar a Mi Rutina");
        btnAgregar.setBackground(new Color(255, 165, 0));
        btnAgregar.setFont(new Font("Arial", Font.BOLD, 12));
        btnAgregar.addActionListener(e -> agregarEjercicioARutina());
        panel.add(btnAgregar, BorderLayout.SOUTH);

        actualizarTablaEjercicios();
        return panel;
    }

    private void actualizarTablaEjercicios() {
        modeloTablaEjer.setRowCount(0);
        String filtro = (String) cmbFiltro.getSelectedItem();
        ArrayList<Ejercicio> lista = controlador.filtrarPorTipo(filtro);
        for (Ejercicio e : lista) {
            // polimorfismo: getTipoMuscular() y getResumen() se llaman dinámicamente
            modeloTablaEjer.addRow(new Object[]{
                e.getNombre(), e.getTipoMuscular(), e.getSeries(), e.getRepeticiones()
            });
        }
    }

    private void mostrarDetalleEjercicio() {
        int fila = tablaEjercicios.getSelectedRow();
        if (fila < 0) return;
        String filtro = (String) cmbFiltro.getSelectedItem();
        ArrayList<Ejercicio> lista = controlador.filtrarPorTipo(filtro);
        if (fila >= lista.size()) return;
        Ejercicio e = lista.get(fila);
        txtDetalleEjer.setText(
            "Nombre: " + e.getNombre() + "\n" +
            "Grupo: " + e.getTipoMuscular() + "\n" +
            "Series: " + e.getSeries() + " x " + e.getRepeticiones() + " reps\n\n" +
            "Descripción:\n" + e.getDescripcion() + "\n\n" +
            "Instrucciones:\n" + e.getInstrucciones()
        );
    }

    private void agregarEjercicioARutina() {
        int fila = tablaEjercicios.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un ejercicio primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String filtro = (String) cmbFiltro.getSelectedItem();
        ArrayList<Ejercicio> lista = controlador.filtrarPorTipo(filtro);
        Ejercicio ejercicio = lista.get(fila);

        // Seleccionar o crear rutina
        ArrayList<Rutina> rutinas = controlador.getRutinas();
        if (rutinas.isEmpty()) {
            String nombre = JOptionPane.showInputDialog(this, "No tienes rutinas. Ingresa el nombre de tu primera rutina:");
            if (nombre == null || nombre.trim().isEmpty()) return;
            try {
                Rutina nueva = new Rutina(nombre.trim());
                nueva.agregarEjercicio(ejercicio);
                controlador.agregarRutina(nueva);
                actualizarListaRutinas();
                JOptionPane.showMessageDialog(this, "Rutina creada y ejercicio agregado.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            String[] nombres = rutinas.stream().map(Rutina::getNombre).toArray(String[]::new);
            String elegida = (String) JOptionPane.showInputDialog(this,
                "Selecciona la rutina:", "Agregar a rutina",
                JOptionPane.PLAIN_MESSAGE, null, nombres, nombres[0]);
            if (elegida == null) return;
            for (Rutina r : rutinas) {
                if (r.getNombre().equals(elegida)) {
                    r.agregarEjercicio(ejercicio);
                    
                    actualizarListaRutinas();
                    JOptionPane.showMessageDialog(this, "Ejercicio agregado a \"" + elegida + "\".");
                    return;
                }
            }
        }
    }

    // ─── PANEL RUTINA ────────────────────────────────────────────────
    private JPanel crearPanelRutina() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Lista de rutinas (izquierda)
        modeloRutinas = new DefaultListModel<>();
        listaRutinas = new JList<>(modeloRutinas);
        listaRutinas.setBorder(BorderFactory.createTitledBorder("Mis Rutinas"));
        listaRutinas.addListSelectionListener(e -> mostrarEjerciciosRutina());

        JPanel panelBotonesRutina = new JPanel(new FlowLayout());
        JButton btnNuevaRutina = new JButton("Nueva Rutina");
        JButton btnEliminarRutina = new JButton("Eliminar");
        btnEliminarRutina.setForeground(Color.RED);
        btnNuevaRutina.addActionListener(e -> crearNuevaRutina());
        btnEliminarRutina.addActionListener(e -> eliminarRutina());
        panelBotonesRutina.add(btnNuevaRutina);
        panelBotonesRutina.add(btnEliminarRutina);

        JPanel izquierda = new JPanel(new BorderLayout());
        izquierda.add(new JScrollPane(listaRutinas), BorderLayout.CENTER);
        izquierda.add(panelBotonesRutina, BorderLayout.SOUTH);
        izquierda.setPreferredSize(new Dimension(220, 0));

        // Ejercicios de la rutina (centro)
        modeloEjerciciosRutina = new DefaultListModel<>();
        listaEjerciciosRutina = new JList<>(modeloEjerciciosRutina);
        listaEjerciciosRutina.setBorder(BorderFactory.createTitledBorder("Ejercicios en la rutina"));

        JButton btnQuitarEj = new JButton("Quitar ejercicio");
        btnQuitarEj.setForeground(Color.RED);
        btnQuitarEj.addActionListener(e -> quitarEjercicioDeRutina());

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(new JScrollPane(listaEjerciciosRutina), BorderLayout.CENTER);
        centro.add(btnQuitarEj, BorderLayout.SOUTH);

        // Exportar (derecha)
        txtExportRutina = new JTextArea();
        txtExportRutina.setEditable(false);
        txtExportRutina.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollExport = new JScrollPane(txtExportRutina);
        scrollExport.setBorder(BorderFactory.createTitledBorder("Vista de exportación"));

        JButton btnExportar = new JButton("📋 Exportar Rutina");
        btnExportar.setBackground(new Color(0, 150, 100));
        btnExportar.setForeground(Color.WHITE);
        btnExportar.addActionListener(e -> exportarRutina());

        JPanel derecha = new JPanel(new BorderLayout());
        derecha.add(scrollExport, BorderLayout.CENTER);
        derecha.add(btnExportar, BorderLayout.SOUTH);

        JSplitPane splitDer = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, centro, derecha);
        splitDer.setDividerLocation(260);
        JSplitPane splitTotal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, izquierda, splitDer);
        splitTotal.setDividerLocation(220);

        panel.add(splitTotal, BorderLayout.CENTER);
        actualizarListaRutinas();
        return panel;
    }

    private void actualizarListaRutinas() {
        modeloRutinas.clear();
        for (Rutina r : controlador.getRutinas()) {
            modeloRutinas.addElement(r);
        }
    }

    private void mostrarEjerciciosRutina() {
        modeloEjerciciosRutina.clear();
        txtExportRutina.setText("");
        Rutina r = listaRutinas.getSelectedValue();
        if (r == null) return;
        for (Ejercicio e : r.getEjercicios()) {
            modeloEjerciciosRutina.addElement(e);
        }
    }

    private void crearNuevaRutina() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la nueva rutina:");
        if (nombre == null || nombre.trim().isEmpty()) return;
        try {
            controlador.agregarRutina(new Rutina(nombre.trim()));
            actualizarListaRutinas();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarRutina() {
        Rutina r = listaRutinas.getSelectedValue();
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Selecciona una rutina primero.");
            return;
        }
        int conf = JOptionPane.showConfirmDialog(this, "¿Eliminar la rutina \"" + r.getNombre() + "\"?");
        if (conf == JOptionPane.YES_OPTION) {
            controlador.eliminarRutina(r);
            actualizarListaRutinas();
            modeloEjerciciosRutina.clear();
        }
    }

    private void quitarEjercicioDeRutina() {
        Rutina r = listaRutinas.getSelectedValue();
        Ejercicio e = listaEjerciciosRutina.getSelectedValue();
        if (r == null || e == null) {
            JOptionPane.showMessageDialog(this, "Selecciona una rutina y un ejercicio.");
            return;
        }
        r.eliminarEjercicio(e);
        
        mostrarEjerciciosRutina();
    }

    private void exportarRutina() {
        Rutina r = listaRutinas.getSelectedValue();
        if (r == null) {
            JOptionPane.showMessageDialog(this, "Selecciona una rutina primero.");
            return;
        }
        txtExportRutina.setText(r.exportar());
    }

    // ─── PANEL ADMIN ──────────────────────────────────────────────────
    private JPanel crearPanelAdmin() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Agregar nuevo ejercicio"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JTextField txtNombre = new JTextField(20);
        JTextField txtDesc = new JTextField(20);
        JTextField txtInstruc = new JTextField(20);
        JSpinner spnSeries = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
        JSpinner spnReps = new JSpinner(new SpinnerNumberModel(12, 1, 50, 1));
        cmbTipoNuevo = new JComboBox<>(new String[]{"Pierna", "Brazo", "Espalda", "Pecho"});

        String[] labels = {"Nombre:", "Descripción:", "Instrucciones:", "Series:", "Reps:", "Tipo:"};
        JComponent[] campos = {txtNombre, txtDesc, txtInstruc, spnSeries, spnReps, cmbTipoNuevo};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            panel.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            panel.add(campos[i], gbc);
        }

        JButton btnGuardar = new JButton("Guardar Ejercicio");
        btnGuardar.setBackground(new Color(255, 165, 0));
        btnGuardar.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        panel.add(btnGuardar, gbc);

        JLabel lblMsg = new JLabel("", SwingConstants.CENTER);
        lblMsg.setForeground(new Color(0, 150, 80));
        gbc.gridy = labels.length + 1;
        panel.add(lblMsg, gbc);

        btnGuardar.addActionListener(e -> {
            try {
                String tipo = (String) cmbTipoNuevo.getSelectedItem();
                String nombre = txtNombre.getText().trim();
                String desc = txtDesc.getText().trim();
                String instruc = txtInstruc.getText().trim();
                int series = (int) spnSeries.getValue();
                int reps = (int) spnReps.getValue();

                if (desc.isEmpty()) desc = "Sin descripción.";
                if (instruc.isEmpty()) instruc = "Sin instrucciones.";

                Ejercicio nuevo = switch (tipo) {
                    case "Pierna" -> new EjercicioPierna(nombre, desc, instruc, series, reps);
                    case "Brazo" -> new EjercicioBrazo(nombre, desc, instruc, series, reps);
                    case "Espalda" -> new EjercicioEspalda(nombre, desc, instruc, series, reps);
                    default -> new EjercicioPecho(nombre, desc, instruc, series, reps);
                };

                controlador.agregarEjercicio(nuevo);
                lblMsg.setText("✓ Ejercicio \"" + nombre + "\" agregado correctamente.");
                actualizarTablaEjercicios();
                txtNombre.setText(""); txtDesc.setText(""); txtInstruc.setText("");

            } catch (Exception ex) {
                lblMsg.setForeground(Color.RED);
                lblMsg.setText("Error: " + ex.getMessage());
            }
        });

        return panel;
    }
}