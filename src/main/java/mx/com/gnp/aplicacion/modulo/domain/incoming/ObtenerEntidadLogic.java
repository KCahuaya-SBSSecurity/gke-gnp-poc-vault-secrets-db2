package mx.com.gnp.aplicacion.modulo.domain.incoming;

import mx.com.gnp.aplicacion.modulo.domain.Entidad;

import java.util.List;
import java.util.Optional;

/**
 * The interface Obtener entidad logic.
 */
public interface ObtenerEntidadLogic {

    /**
     * Obtiene una Entidad por su identificador.
     *
     * @param id Identificador
     * @return {@link Entidad}
     */
    Optional<Entidad> getById(Long id);

    /**
     * Obtiene todas las "Entidad" ordenadas por nombre.
     *
     * @return Lista de {@link Entidad}
     */
    List<Entidad> getAll();

}
