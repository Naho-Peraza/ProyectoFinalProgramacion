package fitness.modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Rutina de ejercicios de un usuario.
 * Usa colecciones (ArrayList) y serialización.
 */
public class Rutina implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private ArrayList<Ejercicio> ejercicios;

    public Rutina(String nombre) {
        if (nombre == null || nombre.isEmpty())
            throw new IllegalArgumentException("El nombre de la rutina no puede estar vacío.");
        this.nombre = nombre;
        this.ejercicios = new ArrayList<>();
    }

    public void agregarEjercicio(Ejercicio e) {
        if (e == null) throw new IllegalArgumentException("El ejercicio no puede ser nulo.");
        ejercicios.add(e);
    }

    public void eliminarEjercicio(Ejercicio e) {
        ejercicios.remove(e);
    }

    public ArrayList<Ejercicio> getEjercicios() { return ejercicios; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String exportar() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RUTINA: ").append(nombre).append(" ===\n\n");
        if (ejercicios.isEmpty()) {
            sb.append("No hay ejercicios en esta rutina.\n");
        } else {
            for (int i = 0; i < ejercicios.size(); i++) {
                Ejercicio ex = ejercicios.get(i);
                sb.append((i + 1)).append(". ").append(ex.getResumen()).append("\n");
                sb.append("   Instrucciones: ").append(ex.getInstrucciones()).append("\n\n");
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() { return nombre + " (" + ejercicios.size() + " ejercicios)"; }
}
