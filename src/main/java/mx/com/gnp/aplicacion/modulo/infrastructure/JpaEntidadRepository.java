package mx.com.gnp.aplicacion.modulo.infrastructure;

import mx.com.gnp.aplicacion.modulo.domain.Entidad;
import mx.com.gnp.aplicacion.modulo.domain.outgoing.EntidadRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * The interface Jpa entidad repository.
 */
public interface JpaEntidadRepository extends EntidadRepository, Repository<Entidad, Long> {

    /**
     * {@inheritDoc}
     *
     * @param nombre the nombre
     * @return the boolean
     */
    @Query("select count(m) > 0 from Entidad m where m.nombre = :nombre")
    boolean existsByNombre(@Param("nombre") String nombre);

    /**
     * {@inheritDoc}
     *
     * @param nombre the nombre
     * @param id     the id
     * @return the boolean
     */
    @Query("select count(m) > 0 from Entidad m where m.nombre = :nombre and m.id != :id")
    boolean existsByNombreAndNotId(@Param("nombre") String nombre, @Param("id") Long id);

}
