
package sommacal.mauro.robots;

import excepciones.EnergiaInvalidaException;
import excepciones.NumeroSerieInvalidoException;


public class RobotDomestico extends Robot {
    private int cantidadTareas;

    public RobotDomestico(String nombre, int nivelEnergia, int numeroSerie, int cantidadTareas) throws EnergiaInvalidaException, NumeroSerieInvalidoException {
        super(nombre, nivelEnergia, numeroSerie);
        this.cantidadTareas = cantidadTareas;
    }

    public int getCantidadTareas() { return cantidadTareas; }

    @Override
    public String getTipo() { return "Doméstico"; }
}