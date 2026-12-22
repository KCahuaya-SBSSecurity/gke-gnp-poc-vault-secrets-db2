package mx.com.gnp.aplicacion.config.datasource;

import mx.com.gnp.aplicacion.modulo.domain.error.ConnectionValidationException;
import mx.com.gnp.aplicacion.modulo.domain.core.CredentialService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.Scheduled;

/******************* IMPORTANTE!!! *********************************/
/* PARA SPRING BOOT 2 USAR 
import javax.annotation.PreDestroy;*/

/* PARA SPRING BOOT 3 USAR
import jakarta.annotation.PreDestroy;*/
/***************************************************************** */
import jakarta.annotation.PreDestroy;
import javax.sql.DataSource;

import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicReference;
/**
 * Configuration for the Data Source with dynamic credential rotation.
 * This class is designed to be proxied by Spring but is not intended
 * to be extended by application code.
 */
@Configuration
@EnableScheduling
public class DataSourceConfig {

    private static final Logger LOG = LoggerFactory.getLogger(DataSourceConfig.class);

    private final CredentialService credentialService;

    private static final int MAX_CONNECTION_RETRIES = 5;
    private static final int MIN_STRING_LENGTH = 3;
    // JDBC Configuration
    @Value("${connection.jdbc.url:}")
    private String jdbcUrl;
    @Value("${spring.cloud.gcp.sql.database-name:}")
    private String gcpDatabaseName;
    
    @Value("${spring.cloud.gcp.sql.instance-connection-name:}")
    private String gcpInstanceConnectionName;

    @Value("${connection.jdbc.driver-class-name:com.mysql.cj.jdbc.Driver}")
    private String driverClassName;

    // HikariCP Configuration
    @Value("${connection.hikari.maximum-pool-size:10}")
    private int maximumPoolSize;

    @Value("${connection.hikari.minimum-idle:2}")
    private int minimumIdle;

    @Value("${connection.hikari.connection-timeout:30000}")
    private long connectionTimeout;

    @Value("${connection.hikari.idle-timeout:600000}")
    private long idleTimeout;

    @Value("${connection.hikari.max-lifetime:1800000}")
    private long maxLifetime;

    @Value("${connection.hikari.pool-name:HikariCP-SM-Vault}")
    private String poolName;

    @Value("${sm-vault.secrets.db-username}")
    private String dbUsername;

    @Value("${sm-vault.secrets.db-password}")
    private String dbPassword;

    // Internal state
    private final AtomicReference<HikariDataSource> currentDataSource = new AtomicReference<>();
    private volatile String currentUsername;
    private volatile String currentPassword;

    public DataSourceConfig(final CredentialService credentialService) {
        this.credentialService = credentialService;
    }
    /**
     * Creates and initializes the DataSource bean with SM-Vault credentials.
     * @return The configured DataSource wrapped in a delegator.
     */
    @Bean(name = "primaryDataSource")
    @Primary
    public DataSource dataSource() {
        String username = credentialService.getSecret(dbUsername);
        String password = credentialService.getSecret(dbPassword);

        HikariDataSource ds = createHikariDataSource(username, password);
        currentDataSource.set(ds);
        currentUsername = username;
        currentPassword = password;

        LOG.info("DataSource initialized - user: {}", username);

        if (LOG.isInfoEnabled()) {
            LOG.info("DataSource initialized - pool: {}, user: {}", poolName, mask(username));
        }
        return new DelegatingDataSource(currentDataSource);
    }

    /**
     * Periodic task to check if credentials have changed in SM-Vault.
     * If changed, it refreshes the underlying connection pool.
     */
    @Scheduled(fixedDelayString = "${connection.credential.refresh-interval-ms:14400000}")
    public void refreshCredentialsIfChanged() {
        try {
            String newUsername = credentialService.getSecret(dbUsername);
            String newPassword = credentialService.getSecret(dbPassword);

            if (!newUsername.equals(currentUsername) || !newPassword.equals(currentPassword)) {
                if (LOG.isInfoEnabled()) {
                    LOG.info("Credentials changed, refreshing DataSource for user: {}", mask(newUsername));
                }
                // Create and validate new DataSource
                HikariDataSource newDs = createHikariDataSource(newUsername, newPassword);
                validateConnection(newDs);

                // Swap and close old
                HikariDataSource oldDs = currentDataSource.getAndSet(newDs);
                currentUsername = newUsername;
                currentPassword = newPassword;
                closeQuietly(oldDs);

                LOG.info("DataSource refreshed successfully");
            }
        } catch (Exception e) {
            LOG.error("Credential refresh failed, keeping current DataSource: {}", e.getMessage());
        }
    }

    private HikariDataSource createHikariDataSource(final String username, final String password) {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(resolveJdbcUrl());
        config.setDriverClassName(driverClassName);
        config.setUsername(username);
        config.setPassword(password);

        config.setMaximumPoolSize(maximumPoolSize);
        config.setMinimumIdle(minimumIdle);
        config.setConnectionTimeout(connectionTimeout);
        config.setIdleTimeout(idleTimeout);
        config.setMaxLifetime(maxLifetime);
        config.setPoolName(poolName);
        config.setRegisterMbeans(false);

        return new HikariDataSource(config);
    }

    private void validateConnection(final HikariDataSource ds) {
        try (var conn = ds.getConnection()) {
            if (!conn.isValid(MAX_CONNECTION_RETRIES)) {
                ds.close();
                throw new ConnectionValidationException("DataSource connection is invalid during initialization.");
            }
        } catch (SQLException e) {
            throw new ConnectionValidationException("Failed to acquire connection for validation", e);
        }
    }

    private void closeQuietly(final HikariDataSource ds) {
        if (ds != null && !ds.isClosed()) {
            try {
                ds.close();
            } catch (Exception e) {
                LOG.warn("Error closing old DataSource: {}", e.getMessage());
            }
        }
    }

    private String mask(final String value) {
        return value == null || value.length() < MIN_STRING_LENGTH ? "***" : value.substring(0, 2) + "***";
    }
    private String resolveJdbcUrl() {
        if (jdbcUrl != null && !jdbcUrl.isBlank()) {
            return jdbcUrl;
        }
    
        if (gcpInstanceConnectionName != null && !gcpInstanceConnectionName.isBlank()
                && gcpDatabaseName != null && !gcpDatabaseName.isBlank()) {
            return String.format(
                "jdbc:mysql:///%s?cloudSqlInstance=%s&socketFactory=com.google.cloud.sql.mysql.SocketFactory",
                gcpDatabaseName,
                gcpInstanceConnectionName
            );
        }
    
        throw new IllegalStateException(
            "No JDBC URL could be resolved. Provide either 'connection.jdbc.url' or both 'spring.cloud.gcp.sql.database-name' and 'spring.cloud.gcp.sql.instance-connection-name'."
        );
    }
    /**
     * Cleanup method executed on bean destruction.
     * Closes the active DataSource connection pool to release resources.
     */
    @PreDestroy
    public void cleanup() {
        closeQuietly(currentDataSource.get());
    }
}