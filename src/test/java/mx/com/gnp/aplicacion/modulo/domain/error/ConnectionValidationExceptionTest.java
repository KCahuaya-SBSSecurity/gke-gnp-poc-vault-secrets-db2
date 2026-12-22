package mx.com.gnp.aplicacion.modulo.domain.error;

import org.junit.jupiter.api.Test;

public class ConnectionValidationExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {
        new ConnectionValidationException("error");
    }

    @Test
    void shouldCreateExceptionWithMessageAndCause() {
        new ConnectionValidationException("error", new RuntimeException("cause"));
    }
}