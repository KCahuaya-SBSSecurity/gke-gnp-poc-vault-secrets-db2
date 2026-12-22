package mx.com.gnp.aplicacion.modulo.domain.incoming;

import mx.com.gnp.aplicacion.modulo.domain.Entidad;
import mx.com.gnp.aplicacion.modulo.domain.incoming.error.EntidadExistsException;

/**
 * The interface Agregar entidad logic.
 */
public interface AgregarEntidadLogic {

    /**
     * Agrega una nueva Entidad.
     *
     * @param entidad {@link Entidad} a agregar
     * @throws EntidadExistsException Si una Entidad con el mismo nombre ya existe
     */
    void agregar(Entidad entidad) throws EntidadExistsException;

    /**
     * Feign agregar entidad.
     *
     * @param entidad the entidad
     * @return the entidad
     */
    Entidad feignAgregar(Entidad entidad);
}
