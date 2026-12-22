package mx.com.gnp.aplicacion.modulo.domain.core;

import mx.com.gnp.secrets.GetSecret;
import org.springframework.stereotype.Service;

@Service
public class CredentialService {
    /**
     * @param secretPath Ruta del secreto en la bóveda de secretos.
     * @return El valor del secreto.
     */

    @GetSecret(description = "Obteniendo el secreto desde la bóveda de secretos")
    public String getSecret(final String secretPath) {
        return null;
    }

}
