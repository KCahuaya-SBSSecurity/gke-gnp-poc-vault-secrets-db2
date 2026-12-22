package mx.com.gnp.errors.domain.incoming;
 
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
 
/**
 * Excepción base para reglas y lógica de negocio.
 * Utilizada para mapear errores controlados en la capa de dominio.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessLogicException extends RuntimeException {
 
    private static final long serialVersionUID = 1L;
 
    private final Object[] args;
 
    public BusinessLogicException() {
        super();
        this.args = new Object[0];
    }
 
    public BusinessLogicException(final String message) {
        super(message);
        this.args = new Object[0];
    }
 
    public BusinessLogicException(final String message, final Throwable cause) {
        super(message, cause);
        this.args = new Object[0];
    }
 
    public BusinessLogicException(final Throwable cause) {
        super(cause);
        this.args = new Object[0];
    }
 
    public BusinessLogicException(final String message, final Object... args) {
        super(message);
        this.args = args != null ? args.clone() : new Object[0];
    }
 
    public BusinessLogicException(final String message, final Throwable cause, final Object... args) {
        super(message, cause);
        this.args = args != null ? args.clone() : new Object[0];
    }
 
    public final Object[] getArgs() {
        return args != null ? args.clone() : new Object[0];
    }
}