package mx.com.gnp.aplicacion.modulo.infrastructure.config.interceptor;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;

/**
 * The type Feign client token.
 */
@Slf4j
public class FeignClientToken implements RequestInterceptor {

    /**
     * Apply.
     *
     * @param template the template
     */
    @Override
    public void apply(final RequestTemplate template) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String jwtToken = (String) authentication.getCredentials();

        if (StringUtils.hasText(jwtToken)) {

            String authorizationHeader = jwtToken.startsWith("Bearer ") ? jwtToken : "Bearer " + jwtToken;

            template.header("Authorization", authorizationHeader);
            template.header("accept", "application/json");
            template.header("Content-Type", "application/json");

            log.info("Se agregó el encabezado de autorización al request de Feign: {}", authorizationHeader);
        } else {
            log.info("No se encontró una autenticación válida para el request de Feign.");

        }
    }
}
