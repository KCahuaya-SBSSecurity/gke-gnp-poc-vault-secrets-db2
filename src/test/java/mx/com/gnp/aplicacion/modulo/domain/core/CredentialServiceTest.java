package mx.com.gnp.aplicacion.modulo.domain.core;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import  mx.com.gnp.secrets.GetSecret;

/**
 * Unit tests for CredentialService.
 * Achieves 100% coverage of the CredentialService class.
 */
class CredentialServiceTest {

    private CredentialService credentialService;

    @BeforeEach
    void setUp() {
        credentialService = new CredentialService();
    }

    @Test
    @DisplayName("getSecret should return null for any secret path")
    void getSecret_shouldReturnNull() {
        // Given
        String secretPath = "${sm-vault.secrets.db-password}";

        // When
        String result = credentialService.getSecret(secretPath);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getSecret should return null for different secret paths")
    void getSecret_withDifferentPaths_shouldReturnNull() {
        // Given
        String secretPath1 = "${sm-vault.secrets.db-username}";
        String secretPath2 = "any/path/to/secret";

        // When
        String result1 = credentialService.getSecret(secretPath1);
        String result2 = credentialService.getSecret(secretPath2);

        // Then
        assertNull(result1);
        assertNull(result2);
    }

    @Test
    @DisplayName("getSecret should return null for null input")
    void getSecret_withNullInput_shouldReturnNull() {
        // When
        String result = credentialService.getSecret(null);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getSecret should return null for empty string")
    void getSecret_withEmptyString_shouldReturnNull() {
        // When
        String result = credentialService.getSecret("");

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("getSecret method should have GetSecret annotation")
    void getSecret_shouldHaveGetSecretAnnotation() throws NoSuchMethodException {
        // Given
        Method method = CredentialService.class.getMethod("getSecret", String.class);

        // When
        GetSecret annotation = method.getAnnotation(GetSecret.class);

        // Then
        assertNotNull(annotation);
        assertEquals("Obteniendo el secreto desde la bóveda de secretos", annotation.description());
    }

    @Test
    @DisplayName("CredentialService should be instantiable")
    void credentialService_shouldBeInstantiable() {
        // When
        CredentialService service = new CredentialService();

        // Then
        assertNotNull(service);
    }
}