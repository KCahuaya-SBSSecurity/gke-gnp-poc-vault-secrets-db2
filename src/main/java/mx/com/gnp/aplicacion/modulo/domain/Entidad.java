package mx.com.gnp.aplicacion.modulo.domain;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * The type Entidad.
 */
@Data
@Entity
@Table(name = "Products")
public class Entidad {

    /**
     * Identificador.
     */
    @Id
    @Column(name = "Id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador de Entidad", example = "1")
    private Long id;

    /**
     * Nombre.
     */
    @Column(name = "Name")
    @Schema(description = "Nombre de Entidad", example = "Ana")
    private String nombre;

    /**
     * Descripción.
     */
    @Column(name = "Category")
    @Schema(type = "string", description = "Email de Entidad", example = "ana@gnp.com")
    private String email;

}
