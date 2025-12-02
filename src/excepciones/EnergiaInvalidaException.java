package excepciones;

public class EnergiaInvalidaException extends Exception {
    public EnergiaInvalidaException() {
        super("Nivel de energía inválido (debe estar entre 0 y 100).");
    }
}