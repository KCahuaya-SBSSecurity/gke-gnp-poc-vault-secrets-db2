package mx.com.gnp.aplicacion.modulo.domain.core;

import lombok.extern.slf4j.Slf4j;
import mx.com.gnp.aplicacion.modulo.domain.Entidad;
import mx.com.gnp.aplicacion.modulo.domain.incoming.AgregarEntidadLogic;
import mx.com.gnp.aplicacion.modulo.domain.incoming.EliminarEntidadLogic;
import mx.com.gnp.aplicacion.modulo.domain.incoming.ModificarEntidadLogic;
import mx.com.gnp.aplicacion.modulo.domain.incoming.ObtenerEntidadLogic;
import mx.com.gnp.aplicacion.modulo.domain.incoming.error.EntidadExistsException;
import mx.com.gnp.aplicacion.modulo.domain.outgoing.EntidadRepository;
import mx.com.gnp.aplicacion.modulo.infrastructure.client.EntidadClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * The type Entidad service.
 */
@Slf4j
@Service
public class EntidadService implements AgregarEntidadLogic, ModificarEntidadLogic, EliminarEntidadLogic, ObtenerEntidadLogic {

    /**
     * Repository para entidades.
     */
    private final EntidadRepository repository;

    /**
     * The Entidad client.
     */
    private final EntidadClient entidadClient;

    /**
     * Instantiates a new Entidad service.
     *
     * @param repository    the repository
     * @param entidadClient the entidad client
     */
    @Autowired
    public EntidadService(final EntidadRepository repository,
                          final EntidadClient entidadClient) {
        this.repository = repository;
        this.entidadClient = entidadClient;
    }

    /**
     * {@inheritDoc}
     *
     * @param id the id
     * @return the by id
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Entidad> getById(final Long id) {

        log.info("Se obtiene entidad por id: {} ", id);

        return repository.findById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @return the all
     */
    @Override
    @Transactional(readOnly = true)
    public List<Entidad> getAll() {

        log.info("Obtener todas las entidades");

        return repository.findByOrderByNombre();
    }

    /**
     * {@inheritDoc}
     *
     * @param entidad the entidad
     */
    @Override
    @Transactional
    public void eliminar(final Entidad entidad) {

        log.info("Entidad eliminado: {}", entidad.getId());

        repository.delete(entidad);
    }

    /**
     * {@inheritDoc}
     *
     * @param entidad the entidad
     */
    @Override
    @Transactional
    public void modificar(final Entidad entidad) {

        log.debug("Modificando Entidad: {}", entidad);

        if (repository.existsByNombreAndNotId(entidad.getNombre(), entidad.getId())) {

            log.info("Entidad existente: {}", entidad.getNombre());
            throw new EntidadExistsException("El nombre '" + entidad.getNombre() + "' ya existe.");
        }

        repository.save(entidad);
    }

    /**
     * {@inheritDoc}
     *
     * @param entidad the entidad
     */
    @Override
    @Transactional
    public void agregar(final Entidad entidad) {

        log.debug("Agregando Entidad: {}", entidad);

        if (repository.existsByNombre(entidad.getNombre())) {

            log.info("Entidad existente: {}", entidad.getNombre());
            throw new EntidadExistsException("El nombre '" + entidad.getNombre() + "' ya existe.");
        }

        repository.save(entidad);
        log.debug("Entidad nueva: {}", entidad);
    }

    /**
     * Feign agregar entidad.
     *
     * @param entidad the entidad
     * @return the entidad
     */
    @Override
    public Entidad feignAgregar(final Entidad entidad) {

        return entidadClient.agregarEntidad(entidad);
    }
}
