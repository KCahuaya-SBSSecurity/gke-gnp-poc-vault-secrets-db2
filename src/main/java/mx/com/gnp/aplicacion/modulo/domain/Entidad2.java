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
@Table(name = "users")
public class Entidad2 {

    /**
     * Identificador.
     */
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador de Entidad", example = "1")
    private Long id;

    /**
     * Nombre.
     */
    @Column(name = "nombre")
    @Schema(description = "Nombre de Entidad", example = "Ana")
    private String nombre;

}
