package mx.com.gnp.aplicacion.modulo.application;

import mx.com.gnp.aplicacion.modulo.application.mapper.EntidadMapper;
import mx.com.gnp.aplicacion.modulo.application.model.EntidadCommand;
import mx.com.gnp.aplicacion.modulo.domain.Entidad;
import mx.com.gnp.aplicacion.modulo.domain.incoming.AgregarEntidadLogic;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * The type Feign controller test.
 *
 * @author Daniel Cordero
 * @version 1.0
 * @since 19 /02/2025
 */
class FeignControllerTest {

    /**
     * The Feign controller.
     */
    @InjectMocks
    FeignController feignController;

    /**
     * The Entidad mapper.
     */
    @Mock
    EntidadMapper entidadMapper;

    /**
     * The Agregar logic.
     */
    @Mock
    AgregarEntidadLogic agregarLogic;

    /**
     * Sets up.
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        entidadMapper = new EntidadMapper();
        feignController = new FeignController(agregarLogic, entidadMapper);
    }

    /**
     * Add.
     */
    @Test
    void add() {

        when(agregarLogic.feignAgregar(any())).thenReturn(new Entidad());

        var respuesta = feignController.add(new EntidadCommand());
        Assertions.assertNotNull(respuesta);

    }
}