package mx.com.gnp.aplicacion.modulo.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * The type Database config.
 */
@Configuration
@EnableJpaRepositories(basePackages = "mx.com.gnp.aplicacion.modulo.infrastructure")
public class DatabaseConfig {
}
