package mx.com.gnp.aplicacion.modulo.application;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mx.com.gnp.aplicacion.modulo.application.mapper.EntidadMapper;
import mx.com.gnp.aplicacion.modulo.application.model.EntidadCommand;
import mx.com.gnp.aplicacion.modulo.domain.Entidad;
import mx.com.gnp.aplicacion.modulo.domain.incoming.AgregarEntidadLogic;
import mx.com.gnp.aplicacion.modulo.domain.incoming.EliminarEntidadLogic;
import mx.com.gnp.aplicacion.modulo.domain.incoming.ModificarEntidadLogic;
import mx.com.gnp.aplicacion.modulo.domain.incoming.ObtenerEntidadLogic;
import mx.com.gnp.errors.application.ResourceNotFoundException;
import mx.com.gnp.errors.application.model.DataErrorEntity;
import mx.com.gnp.errors.application.model.ErrorEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

/**
 * The type Entidad controller.
 */
@Tag(name = "Entidad2")
@RestController
@RequestMapping("/entidades2")
public class EntidadController2 {

    /**
     * Lógica para agregar entidades.
     */
    private final AgregarEntidadLogic agregarLogic;

    /**
     * Lógica para modificar entidades.
     */
    private final ModificarEntidadLogic modificarLogic;

    /**
     * Lógica para eliminar entidades.
     */
    private final EliminarEntidadLogic eliminarLogic;

    /**
     * Lógica para obtener entidades.
     */
    private final ObtenerEntidadLogic obtenerLogic;

    /**
     * Mappper de {@link EntidadMapper}.
     */
    private final EntidadMapper entidadMapper;

    /**
     * Instantiates a new Entidad controller.
     *
     * @param agregarLogic   the agregar logic
     * @param modificarLogic the modificar logic
     * @param eliminarLogic  the eliminar logic
     * @param obtenerLogic   the obtener logic
     * @param entidadMapper  the entidad mapper
     */
    @Autowired
    public EntidadController2(final AgregarEntidadLogic agregarLogic,
                             final ModificarEntidadLogic modificarLogic,
                             final EliminarEntidadLogic eliminarLogic,
                             final ObtenerEntidadLogic obtenerLogic,
                             final EntidadMapper entidadMapper) {
        this.agregarLogic = agregarLogic;
        this.modificarLogic = modificarLogic;
        this.eliminarLogic = eliminarLogic;
        this.obtenerLogic = obtenerLogic;
        this.entidadMapper = entidadMapper;
    }

    /**
     * {@inheritDoc}
     *
     * @return the list
     */
    @Operation(summary = "Obtiene todas las Entidad")
    @ApiResponse(responseCode = "200", description = "Lista de Entidad")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Entidad> list() {
        return obtenerLogic.getAll();
    }

    /**
     * {@inheritDoc}
     *
     * @param id the id
     * @return the optional
     */
    @Operation(summary = "Obtiene una entidad")
    @ApiResponse(responseCode = "200", description = "Entidad")
    @ApiResponse(responseCode = "404", description = "No existe el entidad", content = @Content(schema = @Schema(implementation = ErrorEntity.class)))
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Optional<Entidad> get(final @PathVariable Long id) {
        return obtenerLogic.getById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @param request the request
     * @return the entidad
     */
    @Operation(summary = "Crea una Entidad")
    @ApiResponse(responseCode = "201", description = "Entidad creada")
    @ApiResponse(responseCode = "409", description = "La entidad ya existe", content = @Content(schema = @Schema(implementation = ErrorEntity.class)))
    @ApiResponse(responseCode = "422", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = DataErrorEntity.class)))
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Entidad add(final @Valid @RequestBody EntidadCommand request) {
        Entidad entidad = entidadMapper.toEntidad(request);
        agregarLogic.agregar(entidad);
        return entidad;
    }

    /**
     * {@inheritDoc}
     *
     * @param id      the id
     * @param request the request
     */
    @Operation(summary = "Actualiza una Entidad")
    @ApiResponse(responseCode = "200", description = "Entidad actualizada")
    @ApiResponse(responseCode = "404", description = "No existe la entidad", content = @Content(schema = @Schema(implementation = ErrorEntity.class)))
    @ApiResponse(responseCode = "409", description = "La entidad ya existe", content = @Content(schema = @Schema(implementation = ErrorEntity.class)))
    @ApiResponse(responseCode = "422", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = DataErrorEntity.class)))
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public void modify(final @PathVariable Long id, final @Valid @RequestBody EntidadCommand request) {
        Entidad entidad = get(id).orElseThrow(ResourceNotFoundException::new);
        entidadMapper.merge(request, entidad);
        modificarLogic.modificar(entidad);
    }

    /**
     * {@inheritDoc}
     *
     * @param id the id
     */
    @Operation(summary = "Elimina una Entidad")
    @ApiResponse(responseCode = "200")
    @ApiResponse(responseCode = "404", description = "No existe el entidad", content = @Content(schema = @Schema(implementation = ErrorEntity.class)))
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(final @PathVariable Long id) {
        Entidad entidad = get(id).orElseThrow(ResourceNotFoundException::new);
        eliminarLogic.eliminar(entidad);
    }

}
