package sommacal.mauro.robots;

import excepciones.EnergiaInvalidaException;
import excepciones.NumeroSerieInvalidoException;

public class RobotIndustrial extends Robot {
    private double capacidadCarga;

    public RobotIndustrial(String nombre, int nivelEnergia, int numeroSerie, double capacidadCarga) throws EnergiaInvalidaException, NumeroSerieInvalidoException{
        super(nombre, nivelEnergia, numeroSerie);
        this.capacidadCarga = capacidadCarga;
    }

    public double getCapacidadCarga() { return capacidadCarga; }

    @Override
    public String getTipo() { return "Industrial"; }
}
