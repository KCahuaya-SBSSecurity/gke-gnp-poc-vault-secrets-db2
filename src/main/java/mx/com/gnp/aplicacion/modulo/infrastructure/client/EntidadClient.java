package mx.com.gnp.aplicacion.modulo.infrastructure.client;

import mx.com.gnp.aplicacion.modulo.infrastructure.config.interceptor.FeignClientToken;
import mx.com.gnp.aplicacion.modulo.domain.Entidad;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * The interface Entidad client.
 */
@FeignClient(name = "Entidad", url = "http://localhost:8080", configuration = FeignClientToken.class)
public interface EntidadClient {

    /**
     * Agregar entidad entidad.
     *
     * @param entidad the entidad
     * @return the entidad
     */
    @PostMapping(value = "/entidades", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    Entidad agregarEntidad(@RequestBody Entidad entidad);

}
