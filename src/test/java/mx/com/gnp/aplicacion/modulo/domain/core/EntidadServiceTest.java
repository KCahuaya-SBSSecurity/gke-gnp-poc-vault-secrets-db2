package mx.com.gnp.aplicacion.modulo.domain.core;

import mx.com.gnp.aplicacion.modulo.application.mapper.EntidadMapper;
import mx.com.gnp.aplicacion.modulo.domain.Entidad;
import mx.com.gnp.aplicacion.modulo.domain.incoming.error.EntidadExistsException;
import mx.com.gnp.aplicacion.modulo.domain.outgoing.EntidadRepository;
import mx.com.gnp.aplicacion.modulo.infrastructure.client.EntidadClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The type Entidad service test.
 */
class EntidadServiceTest {

    /**
     * The Entidad service.
     */
    @InjectMocks
    EntidadService entidadService;

    /**
     * The Repository.
     */
    @Mock
    private EntidadRepository repository;

    /**
     * The Entidad mapper.
     */
    @Mock
    EntidadMapper entidadMapper;

    /**
     * The Entidad client.
     */
    @Mock
    private EntidadClient entidadClient;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {

        MockitoAnnotations.initMocks(this);
        entidadMapper = new EntidadMapper();
        entidadService = new EntidadService(repository, entidadClient);
    }

    /**
     * Gets by id.
     */
    @Test
    void getById() {

        var entidadExistente = crearEntidad();
        when(repository.findById(anyLong())).thenReturn(Optional.of(entidadExistente));

        var respuesta = entidadService.getById(1L);

        assertNotNull(respuesta);
    }

    /**
     * Gets all.
     */
    @Test
    void getAll() {

        var entidadExistente = crearEntidad();

        when(repository.findByOrderByNombre()).thenReturn(List.of(entidadExistente));

        var respuesta = entidadService.getAll();

        assertNotNull(respuesta);
    }

    /**
     * Eliminar.
     */
    @Test
    void eliminar() {

        var entidadExistente = crearEntidad();

        when(repository.findById(anyLong())).thenReturn(Optional.of(entidadExistente));

        entidadService.eliminar(entidadExistente);

        verify(repository, times(1)).delete(entidadExistente);

    }

    /**
     * Modificar.
     */
    @Test
    void modificar() {
        var entidadExistente = crearEntidad();

        when(repository.existsByNombreAndNotId(anyString(), anyLong())).thenReturn(false);

        entidadService.modificar(entidadExistente);

        verify(repository).save(entidadExistente);
    }


    /**
     * Modificar entidad existe.
     */
    @Test
    void modificar_EntidadExiste() {
        var entidadExistente = crearEntidad();

        when(repository.existsByNombreAndNotId(anyString(), anyLong())).thenReturn(true);

        assertThrows(EntidadExistsException.class, () -> entidadService.modificar(entidadExistente));
    }

    /**
     * Agregar.
     */
    @Test
    void agregar() {

        var entidadExistente = crearEntidad();

        when(repository.existsByNombre(anyString())).thenReturn(false);

        entidadService.agregar(entidadExistente);

        verify(repository).save(entidadExistente);
    }

    /**
     * Agregar entidad existe.
     */
    @Test
    void agregar_EntidadExiste() {

        var entidadExistente = crearEntidad();

        when(repository.existsByNombre(anyString())).thenReturn(true);

        assertThrows(EntidadExistsException.class, () -> entidadService.agregar(entidadExistente));

    }

    /**
     * Feign agregar.
     */
    @Test
    void feignAgregar() {
        when(entidadClient.agregarEntidad(any())).thenReturn(new Entidad());

        var respuesta = entidadService.feignAgregar(new Entidad());

        assertNotNull(respuesta);
    }

    /**
     * Crear entidad entidad.
     *
     * @return the entidad
     */
    private Entidad crearEntidad() {

        var entidadExistente = new Entidad();

        entidadExistente.setId(1L);
        entidadExistente.setNombre("Ana");
        entidadExistente.setEmail("ana@gnp.com");

        return entidadExistente;
    }
}