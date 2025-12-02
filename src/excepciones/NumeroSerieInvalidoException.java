
package excepciones;

public class NumeroSerieInvalidoException extends Exception {
    public NumeroSerieInvalidoException() {
        super("Número de serie inválido (debe ser mayor que 0).");
    }
}