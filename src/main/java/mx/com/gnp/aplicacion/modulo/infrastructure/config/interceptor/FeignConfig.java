package mx.com.gnp.aplicacion.modulo.infrastructure.config.interceptor;

import feign.RequestInterceptor;
import feign.Response;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import mx.com.gnp.errors.domain.incoming.BusinessLogicException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.ObjectUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * The type Feign config.
 */
@Slf4j
@Configuration
public class FeignConfig {

    /**
     * Request interceptor request interceptor.
     *
     * @return the request interceptor
     */
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new FeignClientToken();
    }

    /**
     * Retryer retryer.
     *
     * @return the retryer
     */
    @Bean
    public Retryer retryer() {
        return Retryer.NEVER_RETRY;
    }

    /**
     * Error decoder error decoder.
     *
     * @return the error decoder
     */
    @Bean
    public ErrorDecoder errorDecoder() {
        return (metodo, respuesta) -> {

            String body = obtenerCuerpo(respuesta);
            int codigoEstatus = respuesta.status();

            log.info("Error en la consulta: {} {} {}", codigoEstatus, body, metodo);

            throw new BusinessLogicException("Ocurrio un error al hacer la consulta al servicio: " + respuesta.request().url());
        };
    }

    /**
     * Obtener cuerpo string.
     *
     * @param respuesta the respuesta
     * @return the string
     */
    private String obtenerCuerpo(final Response respuesta) {

        if (ObjectUtils.isEmpty(respuesta.body())) {
            return null;
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            respuesta.body().asInputStream().transferTo(outputStream);

            return outputStream.toString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            return null;
        }
    }
}
