package sommacal.mauro.robots;

import excepciones.EnergiaInvalidaException;
import excepciones.NumeroSerieInvalidoException;

import java.util.Objects;

public abstract class Robot {
    protected String nombre;
    protected int nivelEnergia;
    protected int numeroSerie;

    public Robot(String nombre, int nivelEnergia, int numeroSerie) 
            throws EnergiaInvalidaException, NumeroSerieInvalidoException {
        validarDatos(nombre, nivelEnergia, numeroSerie);
        this.nombre = nombre;
        this.nivelEnergia = nivelEnergia;
        this.numeroSerie = numeroSerie;
    }

    public static void validarDatos(String nombre, int nivelEnergia, int numeroSerie)
            throws EnergiaInvalidaException, NumeroSerieInvalidoException {
        if (nivelEnergia < 0 || nivelEnergia > 100) {
            throw new EnergiaInvalidaException();
        }
        if (numeroSerie <= 0) {
            throw new NumeroSerieInvalidoException();
        }
    }

    public abstract String getTipo();

    public String getNombre() {
        return nombre;
    }

    public int getNivelEnergia() {
        return nivelEnergia;
    }

    public int getNumeroSerie() {
        return numeroSerie;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Robot)) return false;
        Robot robot = (Robot) o;
        return numeroSerie == robot.numeroSerie;
    }

    @Override
    public int hashCode() {
        return Objects.hash(numeroSerie);
    }

    @Override
    public String toString() {
        return getTipo() + " - Nombre: " + nombre + ", Energía: " + nivelEnergia + ", Serie: " + numeroSerie;
    }
}