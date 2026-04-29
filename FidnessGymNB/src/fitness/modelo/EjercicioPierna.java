
package fitness.modelo;

/**
 *
 * @author nahop
 */
public class EjercicioPierna extends Ejercicio {
    public EjercicioPierna(String nombre, String descripcion, String instrucciones, int series, int reps) {
        super(nombre, descripcion, instrucciones, series, reps);
    }
    @Override
    public String getTipoMuscular() { return "Pierna"; }
}