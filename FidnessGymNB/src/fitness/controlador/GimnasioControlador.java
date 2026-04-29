package fitness.controlador;

import fitness.modelo.*;
import fitness.red.BaseDatos;
import java.util.ArrayList;

/**
 * Controlador principal: maneja usuarios, ejercicios y rutinas.
 * Ahora usa Apache Derby como base de datos en vez de archivos .dat.
 *
 * Demuestra: MVC, colecciones, excepciones, base de datos (Derby/JDBC).
 *
 * @author Fidness Gym
 */
public class GimnasioControlador {

    private ArrayList<Ejercicio> ejercicios;
    private ArrayList<Rutina>    rutinas;
    private Usuario              usuarioActual;
    private BaseDatos            baseDatos;

    public GimnasioControlador() {
        ejercicios = new ArrayList<>();
        rutinas    = new ArrayList<>();
        baseDatos  = new BaseDatos();
        cargarEjercicios();
        cargarRutinasDesdeBD();
    }

    private void cargarEjercicios() {
        ejercicios.add(new EjercicioPierna("Sentadilla",
                "Ejercicio compuesto de pierna",
                "1. Pies al ancho de hombros.\n2. Baja hasta 90.\n3. Sube empujando los talones.", 4, 12));
        ejercicios.add(new EjercicioPierna("Prensa de pierna",
                "Ejercicio de cuadriceps en maquina",
                "1. Sientate en la maquina.\n2. Coloca los pies a la altura de los hombros.\n3. Empuja.", 3, 15));
        ejercicios.add(new EjercicioPierna("Zancadas",
                "Ejercicio unilateral de pierna",
                "1. Paso largo al frente.\n2. Baja la rodilla trasera.\n3. Empuja para volver.", 3, 12));
        ejercicios.add(new EjercicioBrazo("Curl de biceps",
                "Ejercicio aislado de biceps",
                "1. Agarra mancuernas con palmas arriba.\n2. Sube contrayendo.\n3. Baja lentamente.", 3, 12));
        ejercicios.add(new EjercicioBrazo("Extension de triceps",
                "Ejercicio de triceps con polea",
                "1. Agarra la cuerda.\n2. Extiende los brazos.\n3. Regresa controlado.", 3, 15));
        ejercicios.add(new EjercicioEspalda("Jalon al pecho",
                "Ejercicio de dorsal en maquina",
                "1. Agarra la barra con agarre ancho.\n2. Jala hacia el pecho.\n3. Controla el regreso.", 4, 10));
        ejercicios.add(new EjercicioEspalda("Remo con barra",
                "Ejercicio de espalda media",
                "1. Inclinate 45 grados.\n2. Jala la barra al abdomen.\n3. Aprieta la espalda.", 4, 10));
        ejercicios.add(new EjercicioPecho("Press de banca",
                "Ejercicio compuesto de pecho",
                "1. Acuestate en la banca.\n2. Baja la barra al pecho.\n3. Empuja hasta extender.", 4, 8));
        ejercicios.add(new EjercicioPecho("Aperturas con mancuernas",
                "Ejercicio de pecho con mancuernas",
                "1. Acuestate con mancuernas en alto.\n2. Abre los brazos.\n3. Cierra contrayendo.", 3, 12));
    }

    public Usuario login(String username, String password) throws Exception {
        usuarioActual = baseDatos.autenticar(username, password);
        return usuarioActual;
    }

    public void logout() { usuarioActual = null; }

    public ArrayList<Ejercicio> getEjercicios() { return ejercicios; }

    public ArrayList<Ejercicio> filtrarPorTipo(String tipo) {
        ArrayList<Ejercicio> resultado = new ArrayList<>();
        for (Ejercicio e : ejercicios) {
            if (tipo.equals("Todos") || e.getTipoMuscular().equalsIgnoreCase(tipo)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public void agregarEjercicio(Ejercicio e) throws Exception {
        if (e == null) throw new Exception("El ejercicio no puede ser nulo.");
        for (Ejercicio ex : ejercicios) {
            if (ex.getNombre().equalsIgnoreCase(e.getNombre()))
                throw new Exception("Ya existe un ejercicio con ese nombre.");
        }
        ejercicios.add(e);
    }

    public ArrayList<Rutina> getRutinas() { return rutinas; }

    public void agregarRutina(Rutina r) throws Exception {
        if (r == null) throw new Exception("La rutina no puede ser nula.");
        rutinas.add(r);
        String user = usuarioActual != null ? usuarioActual.getUsername() : "sistema";
        baseDatos.guardarRutina(r, user);
    }

    public void eliminarRutina(Rutina r) {
        rutinas.remove(r);
        String user = usuarioActual != null ? usuarioActual.getUsername() : "sistema";
        baseDatos.eliminarRutina(r.getNombre(), user);
    }

    private void cargarRutinasDesdeBD() {
        ArrayList<String> nombres = baseDatos.obtenerNombresRutinas();
        for (String nombre : nombres) {
            try { rutinas.add(new Rutina(nombre)); } catch (Exception ignored) {}
        }
        System.out.println("[Controlador] Rutinas desde BD: " + rutinas.size());
    }

    public Usuario getUsuarioActual() { return usuarioActual; }

    public void cerrar() { baseDatos.cerrar(); }
}
