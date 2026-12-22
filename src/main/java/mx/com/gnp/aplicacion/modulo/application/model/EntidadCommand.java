package mx.com.gnp.aplicacion.modulo.application.model;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Command Entidad.
 */
@Data
public class EntidadCommand {

    /**
     * Nombre de la entidad.
     */
    @NotBlank
    @Schema(description = "Nombre de la Entidad", example = "Perro")
    private String nombre;

    /**
     * Descripción de la entidad.
     */
    @NotBlank
    @Schema(description = "Descripción de la Entidad", example = "El perro es uno de los animales domésticos más antiguos del mundo.")
    private String descripcion;

}
