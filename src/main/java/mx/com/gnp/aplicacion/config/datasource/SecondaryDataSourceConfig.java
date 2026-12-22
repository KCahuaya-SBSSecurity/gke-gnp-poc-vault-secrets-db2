package mx.com.gnp.aplicacion.config.datasource;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PreDestroy;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import mx.com.gnp.aplicacion.modulo.domain.core.CredentialService;
import mx.com.gnp.aplicacion.modulo.domain.error.ConnectionValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Configuration for the secondary DataSource with dynamic credential rotation.
 * This class is designed to be proxied by Spring and is not intended
 * to be extended by application code.
 */
@Configuration
public class SecondaryDataSourceConfig {

    private static final Logger LOG = LoggerFactory.getLogger(SecondaryDataSourceConfig.class);

    private static final int MAX_CONNECTION_RETRIES = 5;
    private static final int MIN_STRING_LENGTH = 3;

    private final CredentialService credentialService;

    // JDBC Configuration
    @Value("${connection-secondary.jdbc.url:}")
    private String jdbcUrl;

    @Value("${connection-secondary.jdbc.driver-class-name:com.ibm.db2.jcc.DB2Driver}")
    private String driverClassName;

    // HikariCP Configuration
    @Value("${connection-secondary.hikari.maximum-pool-size:10}")
    private int maximumPoolSize;

    @Value("${connection-secondary.hikari.minimum-idle:2}")
    private int minimumIdle;

    @Value("${connection-secondary.hikari.connection-timeout:30000}")
    private long connectionTimeout;

    @Value("${connection-secondary.hikari.idle-timeout:600000}")
    private long idleTimeout;

    @Value("${connection-secondary.hikari.max-lifetime:1800000}")
    private long maxLifetime;

    @Value("${connection-secondary.hikari.pool-name:Secondary-HikariCP}")
    private String poolName;

    // Secrets Manager paths
    @Value("${sm-vault.secrets.db-username2}")
    private String dbUsername2;

    @Value("${sm-vault.secrets.db-password2}")
    private String dbPassword2;

    // Internal state
    private final AtomicReference<HikariDataSource> currentDataSource = new AtomicReference<>();
    private volatile String currentUsername;
    private volatile String currentPassword;

    public SecondaryDataSourceConfig(final CredentialService credentialService) {
        this.credentialService = credentialService;
    }

    /**
     * Creates and initializes the secondary DataSource bean with SM-Vault credentials.
     *
     * @return The configured secondary DataSource wrapped in a delegator.
     */
    @Bean(name = "secondaryDataSource")
    public DataSource secondaryDataSource() {
        String username = credentialService.getSecret(dbUsername2);
        String password = credentialService.getSecret(dbPassword2);

        HikariDataSource ds = createHikariDataSource(username, password);
        currentDataSource.set(ds);
        currentUsername = username;
        currentPassword = password;

        if (LOG.isInfoEnabled()) {
            LOG.info("Secondary DataSource initialized - pool: {}, user: {}", poolName, mask(username));
        }
        return new DelegatingDataSource(currentDataSource);
    }

    /**
     * Periodic task to check if secondary credentials have changed in SM-Vault.
     * If changed, it refreshes the underlying connection pool.
     */
    @Scheduled(fixedDelayString = "${connection-secondary.credential.refresh-interval-ms:14400000}")
    public void refreshSecondaryCredentialsIfChanged() {
        try {
            String newUsername = credentialService.getSecret(dbUsername2);
            String newPassword = credentialService.getSecret(dbPassword2);

            if (newUsername == null || newPassword == null) {
                LOG.warn("Secondary credential refresh returned null secret, keeping current DataSource");
                return;
            }

            if (!newUsername.equals(currentUsername) || !newPassword.equals(currentPassword)) {
                if (LOG.isInfoEnabled()) {
                    LOG.info("Secondary credentials changed, refreshing DataSource for user: {}", mask(newUsername));
                }
                HikariDataSource newDs = createHikariDataSource(newUsername, newPassword);
                validateConnection(newDs);

                HikariDataSource oldDs = currentDataSource.getAndSet(newDs);
                currentUsername = newUsername;
                currentPassword = newPassword;
                closeQuietly(oldDs);

                LOG.info("Secondary DataSource refreshed successfully");
            }
        } catch (Exception e) {
            LOG.error("Secondary credential refresh failed, keeping current DataSource: {}", e.getMessage());
        }
    }

    private HikariDataSource createHikariDataSource(final String username, final String password) {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(jdbcUrl);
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
                throw new ConnectionValidationException("Secondary DataSource connection is invalid.");
            }
        } catch (SQLException e) {
            throw new ConnectionValidationException("Failed to acquire connection for secondary validation", e);
        }
    }

    private void closeQuietly(final HikariDataSource ds) {
        if (ds != null && !ds.isClosed()) {
            try {
                ds.close();
            } catch (Exception e) {
                LOG.warn("Error closing old secondary DataSource: {}", e.getMessage());
            }
        }
    }

    private String mask(final String value) {
        return value == null || value.length() < MIN_STRING_LENGTH
            ? "***"
            : value.substring(0, 2) + "***";
    }

    /**
     * Cleanup method executed on bean destruction.
     * Closes the active secondary DataSource connection pool to release resources.
     */
    @PreDestroy
    public void cleanup() {
        closeQuietly(currentDataSource.get());
    }
}