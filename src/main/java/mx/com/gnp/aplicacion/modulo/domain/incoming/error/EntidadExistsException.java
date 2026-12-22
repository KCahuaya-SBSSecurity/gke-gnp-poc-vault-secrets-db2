package mx.com.gnp.aplicacion.modulo.domain.incoming.error;

import mx.com.gnp.errors.domain.incoming.BusinessLogicException;

import java.io.Serial;

/**
 * The type Entidad exists exception.
 */
public class EntidadExistsException extends BusinessLogicException {

    /**
     * serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = -2438248644051707684L;

    /**
     * Instantiates a new Entidad exists exception.
     *
     * @param message Mensaje de la excepción.
     */
    public EntidadExistsException(final String message) {
        super(message);
    }

}
