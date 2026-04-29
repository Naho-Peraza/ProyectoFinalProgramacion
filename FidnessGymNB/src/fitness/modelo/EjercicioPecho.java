/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package fitness.modelo;

/**
 *
 * @author nahop
 */

public class EjercicioPecho extends Ejercicio {
    public EjercicioPecho(String nombre, String descripcion, String instrucciones, int series, int reps) {
        super(nombre, descripcion, instrucciones, series, reps);
    }
    @Override
    public String getTipoMuscular() { return "Pecho"; }
}

