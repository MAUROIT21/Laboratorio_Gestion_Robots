package excepciones;

public class NumeroSerieDuplicadoException extends Exception {
    public NumeroSerieDuplicadoException() {
        super("Ya existe un robot con ese número de serie.");
    }
}