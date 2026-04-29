
package fitness.modelo;

/**
 *
 * @author nahop
 */
public class EjercicioEspalda extends Ejercicio {
    public EjercicioEspalda(String nombre, String descripcion, String instrucciones, int series, int reps) {
        super(nombre, descripcion, instrucciones, series, reps);
    }
    @Override
    public String getTipoMuscular() { return "Espalda"; }
}

