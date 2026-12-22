package mx.com.gnp.aplicacion.modulo.domain.incoming;

import mx.com.gnp.aplicacion.modulo.domain.Entidad;
import mx.com.gnp.aplicacion.modulo.domain.incoming.error.EntidadExistsException;

/**
 * The interface Modificar entidad logic.
 */
public interface ModificarEntidadLogic {

    /**
     * Modifica un Entidad.
     *
     * @param entidad Entidad a modificar
     * @throws EntidadExistsException Si ya existe un entidad con el mismo nombre
     */
    void modificar(Entidad entidad) throws EntidadExistsException;

}
