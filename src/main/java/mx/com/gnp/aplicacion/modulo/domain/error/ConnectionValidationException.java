package mx.com.gnp.aplicacion.modulo.domain.error;

public class ConnectionValidationException extends RuntimeException {
    public ConnectionValidationException(final String message) {
        super(message);
    }
  public ConnectionValidationException(final String message, final Throwable cause) {
        super(message, cause);
    }
}