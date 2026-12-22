package mx.com.gnp.aplicacion.modulo.application;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mx.com.gnp.aplicacion.modulo.application.mapper.EntidadMapper;
import mx.com.gnp.aplicacion.modulo.application.model.EntidadCommand;
import mx.com.gnp.aplicacion.modulo.domain.Entidad;
import mx.com.gnp.aplicacion.modulo.domain.incoming.AgregarEntidadLogic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * The type Entidad controller.
 */
@Tag(name = "Feign")
@RestController
@RequestMapping("/feign")
public class FeignController {

    /**
     * Mappper de {@link EntidadMapper}.
     */
    private final EntidadMapper entidadMapper;

    /**
     * Lógica para agregar entidades.
     */
    private final AgregarEntidadLogic agregarLogic;


    /**
     * Instantiates a new Feign controller.
     *
     * @param agregarLogic  the agregar logic
     * @param entidadMapper the entidad mapper
     */
    @Autowired
    public FeignController(final AgregarEntidadLogic agregarLogic,
                           final EntidadMapper entidadMapper) {
        this.entidadMapper = entidadMapper;
        this.agregarLogic = agregarLogic;
    }


    /**
     * Add entidad.
     *
     * @param request the request
     * @return the entidad
     */
    @Operation(
            summary = "Crea una entidad con consumo Feign",
            description = "Este endpoint permite agregar una entidad utilizando Feign Client. "
                    + "El token JWT de la petición original se extrae automáticamente y se envía "
                    + "en la cabecera de autorización para autenticar la solicitud en el servicio externo."
    )
    @ApiResponse(responseCode = "201", description = "Entidad creada exitosamente")
    @ApiResponse(responseCode = "400", description = "Solicitud inválida")
    @ApiResponse(responseCode = "401", description = "No autorizado")
    @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    @PostMapping(value = "/agrega-entidad", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Entidad add(final @Valid @RequestBody EntidadCommand request) {

        Entidad entidad = entidadMapper.toEntidad(request);
        return agregarLogic.feignAgregar(entidad);
    }
}