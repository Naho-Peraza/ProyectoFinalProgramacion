
package fitness.modelo;
/**
 *
 * @author nahop
 */
import java.io.Serializable;

public abstract class Ejercicio implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private String descripcion;
    private String instrucciones;
    private int series;
    private int repeticiones;

    public Ejercicio(String nombre, String descripcion, String instrucciones, int series, int repeticiones) {
        if (nombre == null || nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre del ejercicio no puede estar vacío.");
        }
        if (series <= 0 || repeticiones <= 0) {
            throw new IllegalArgumentException("Series y repeticiones deben ser mayores a 0.");
        }
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.instrucciones = instrucciones;
        this.series = series;
        this.repeticiones = repeticiones;
    }

    // Método abstracto: polimorfismo
    public abstract String getTipoMuscular();

    // Método que cada subclase puede sobreescribir: polimorfismo
    public String getResumen() {
        return "[" + getTipoMuscular() + "] " + nombre + " — " + series + " series x " + repeticiones + " reps";
    }

    // Getters
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getInstrucciones() { return instrucciones; }
    public int getSeries() { return series; }
    public int getRepeticiones() { return repeticiones; }

    // Setters
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setInstrucciones(String instrucciones) { this.instrucciones = instrucciones; }
    public void setSeries(int series) { this.series = series; }
    public void setRepeticiones(int repeticiones) { this.repeticiones = repeticiones; }

    @Override
    public String toString() {
        return getResumen();
    }
}
