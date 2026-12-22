package mx.com.gnp.aplicacion.modulo.domain.incoming;

import mx.com.gnp.aplicacion.modulo.domain.Entidad;

/**
 * The interface Eliminar entidad logic.
 */
public interface EliminarEntidadLogic {

    /**
     * Elimina un Entidad.
     *
     * @param entidad {@link Entidad} a eliminar
     */
    void eliminar(Entidad entidad);

}
