package mx.com.gnp.aplicacion.modulo.application;

import mx.com.gnp.aplicacion.modulo.application.mapper.EntidadMapper;
import mx.com.gnp.aplicacion.modulo.application.model.EntidadCommand;
import mx.com.gnp.aplicacion.modulo.domain.Entidad;
import mx.com.gnp.aplicacion.modulo.domain.incoming.AgregarEntidadLogic;
import mx.com.gnp.aplicacion.modulo.domain.incoming.EliminarEntidadLogic;
import mx.com.gnp.aplicacion.modulo.domain.incoming.ModificarEntidadLogic;
import mx.com.gnp.aplicacion.modulo.domain.incoming.ObtenerEntidadLogic;
import mx.com.gnp.errors.application.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The type Entidad controller test.
 */
class EntidadControllerTest {

    /**
     * The Entidad controller.
     */
    @InjectMocks
    EntidadController entidadController;

    /**
     * The Agregar logic.
     */
    @Mock
    private AgregarEntidadLogic agregarLogic;

    /**
     * The Modificar logic.
     */
    @Mock
    private ModificarEntidadLogic modificarLogic;

    /**
     * The Eliminar logic.
     */
    @Mock
    private EliminarEntidadLogic eliminarLogic;

    /**
     * The Obtener logic.
     */
    @Mock
    private ObtenerEntidadLogic obtenerLogic;

    /**
     * The Entidad mapper.
     */
    @Mock
    private EntidadMapper entidadMapper;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {

        MockitoAnnotations.openMocks(this);

        entidadMapper = new EntidadMapper();

        entidadController = new EntidadController(agregarLogic,
                modificarLogic,
                eliminarLogic,
                obtenerLogic,
                entidadMapper);
    }

    /**
     * List.
     */
    @Test
    void list() {
        when(obtenerLogic.getAll()).thenReturn(new ArrayList<>());

        var respuesta = entidadController.list();

        assertNotNull(respuesta);
    }

    /**
     * Get.
     */
    @Test
    void get() {
        when(obtenerLogic.getById(anyLong())).thenReturn(Optional.of(new Entidad()));

        var respuesta = entidadController.get(1L);

        assertNotNull(respuesta);
    }

    /**
     * Add.
     */
    @Test
    void add() {
        Mockito.doNothing().when(agregarLogic).agregar(any());

        entidadController.add(new EntidadCommand());

        verify(agregarLogic, times(1)).agregar(ArgumentMatchers.any());
    }

    /**
     * Modify.
     */
    @Test
    void modify() {
        var entidad = crearEntidad();
        when(entidadController.get(anyLong())).thenReturn(Optional.of(entidad));
        Mockito.doNothing().when(modificarLogic).modificar(any());

        entidadController.modify(1L, new EntidadCommand());

        verify(modificarLogic, times(1)).modificar(ArgumentMatchers.any());
    }

    /**
     * Modify no existe entidad.
     */
    @Test
    void modify_NoExisteEntidad() {

        var entidadCommand = new EntidadCommand();
        Mockito.doNothing().when(modificarLogic).modificar(any());

        assertThrows(ResourceNotFoundException.class, () -> entidadController.modify(1L, entidadCommand));
    }

    /**
     * Delete.
     */
    @Test
    void delete() {
        var entidad = crearEntidad();
        when(entidadController.get(anyLong())).thenReturn(Optional.of(entidad));
        Mockito.doNothing().when(eliminarLogic).eliminar(any());

        entidadController.delete(1L);

        verify(eliminarLogic, times(1)).eliminar(ArgumentMatchers.any());

    }

    /**
     * Delete no existe entidad.
     */
    @Test
    void delete_NoExisteEntidad() {
        Mockito.doNothing().when(eliminarLogic).eliminar(any());

        assertThrows(ResourceNotFoundException.class, () -> entidadController.delete(1L));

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