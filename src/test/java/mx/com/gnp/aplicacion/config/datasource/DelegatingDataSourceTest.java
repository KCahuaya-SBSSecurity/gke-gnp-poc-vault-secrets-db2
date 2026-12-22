package mx.com.gnp.aplicacion.config.datasource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for DelegatingDataSource.
 * Achieves 100% coverage of the DelegatingDataSource class.
 */
@ExtendWith(MockitoExtension.class)
class DelegatingDataSourceTest {

    @Mock
    private DataSource mockDataSource;

    @Mock
    private Connection mockConnection;

    @Mock
    private PrintWriter mockPrintWriter;

    @Mock
    private Logger mockLogger;

    private AtomicReference<DataSource> dataSourceReference;
    private DelegatingDataSource delegatingDataSource;

    @BeforeEach
    void setUp() {
        dataSourceReference = new AtomicReference<>(mockDataSource);
        delegatingDataSource = new DelegatingDataSource(dataSourceReference);
    }

    @Test
    @DisplayName("Constructor should accept AtomicReference of DataSource")
    void constructor_shouldAcceptAtomicReference() {
        // Given
        AtomicReference<DataSource> ref = new AtomicReference<>(mockDataSource);

        // When
        DelegatingDataSource ds = new DelegatingDataSource(ref);

        // Then
        assertNotNull(ds);
    }

    @Test
    @DisplayName("getConnection should delegate to underlying DataSource")
    void getConnection_shouldDelegateToUnderlyingDataSource() throws SQLException {
        // Given
        when(mockDataSource.getConnection()).thenReturn(mockConnection);

        // When
        Connection result = delegatingDataSource.getConnection();

        // Then
        assertSame(mockConnection, result);
        verify(mockDataSource).getConnection();
    }

    @Test
    @DisplayName("getConnection with credentials should delegate to underlying DataSource")
    void getConnection_withCredentials_shouldDelegateToUnderlyingDataSource() throws SQLException {
        // Given
        String username = "testUser";
        String password = "testPassword";
        when(mockDataSource.getConnection(username, password)).thenReturn(mockConnection);

        // When
        Connection result = delegatingDataSource.getConnection(username, password);

        // Then
        assertSame(mockConnection, result);
        verify(mockDataSource).getConnection(username, password);
    }

    @Test
    @DisplayName("getLogWriter should delegate to underlying DataSource")
    void getLogWriter_shouldDelegateToUnderlyingDataSource() throws SQLException {
        // Given
        when(mockDataSource.getLogWriter()).thenReturn(mockPrintWriter);

        // When
        PrintWriter result = delegatingDataSource.getLogWriter();

        // Then
        assertSame(mockPrintWriter, result);
        verify(mockDataSource).getLogWriter();
    }

    @Test
    @DisplayName("setLogWriter should delegate to underlying DataSource")
    void setLogWriter_shouldDelegateToUnderlyingDataSource() throws SQLException {
        // When
        delegatingDataSource.setLogWriter(mockPrintWriter);

        // Then
        verify(mockDataSource).setLogWriter(mockPrintWriter);
    }

    @Test
    @DisplayName("setLoginTimeout should delegate to underlying DataSource")
    void setLoginTimeout_shouldDelegateToUnderlyingDataSource() throws SQLException {
        // Given
        int timeout = 30;

        // When
        delegatingDataSource.setLoginTimeout(timeout);

        // Then
        verify(mockDataSource).setLoginTimeout(timeout);
    }

    @Test
    @DisplayName("getLoginTimeout should delegate to underlying DataSource")
    void getLoginTimeout_shouldDelegateToUnderlyingDataSource() throws SQLException {
        // Given
        int expectedTimeout = 60;
        when(mockDataSource.getLoginTimeout()).thenReturn(expectedTimeout);

        // When
        int result = delegatingDataSource.getLoginTimeout();

        // Then
        assertEquals(expectedTimeout, result);
        verify(mockDataSource).getLoginTimeout();
    }

    @Test
    @DisplayName("getParentLogger should delegate to underlying DataSource")
    void getParentLogger_shouldDelegateToUnderlyingDataSource() throws SQLFeatureNotSupportedException {
        // Given
        when(mockDataSource.getParentLogger()).thenReturn(mockLogger);

        // When
        Logger result = delegatingDataSource.getParentLogger();

        // Then
        assertSame(mockLogger, result);
        verify(mockDataSource).getParentLogger();
    }

    @Test
    @DisplayName("unwrap should delegate to underlying DataSource")
    void unwrap_shouldDelegateToUnderlyingDataSource() throws SQLException {
        // Given
        when(mockDataSource.unwrap(DataSource.class)).thenReturn(mockDataSource);

        // When
        DataSource result = delegatingDataSource.unwrap(DataSource.class);

        // Then
        assertSame(mockDataSource, result);
        verify(mockDataSource).unwrap(DataSource.class);
    }

    @Test
    @DisplayName("isWrapperFor should delegate to underlying DataSource")
    void isWrapperFor_shouldDelegateToUnderlyingDataSource() throws SQLException {
        // Given
        when(mockDataSource.isWrapperFor(DataSource.class)).thenReturn(true);

        // When
        boolean result = delegatingDataSource.isWrapperFor(DataSource.class);

        // Then
        assertTrue(result);
        verify(mockDataSource).isWrapperFor(DataSource.class);
    }

    @Test
    @DisplayName("isWrapperFor should return false when delegate returns false")
    void isWrapperFor_shouldReturnFalse_whenDelegateReturnsFalse() throws SQLException {
        // Given
        when(mockDataSource.isWrapperFor(String.class)).thenReturn(false);

        // When
        boolean result = delegatingDataSource.isWrapperFor(String.class);

        // Then
        assertFalse(result);
        verify(mockDataSource).isWrapperFor(String.class);
    }

    @Test
    @DisplayName("Should use updated DataSource when AtomicReference is changed")
    void shouldUseUpdatedDataSource_whenAtomicReferenceIsChanged() throws SQLException {
        // Given
        DataSource newMockDataSource = mock(DataSource.class);
        Connection newMockConnection = mock(Connection.class);
        when(newMockDataSource.getConnection()).thenReturn(newMockConnection);

        // When
        dataSourceReference.set(newMockDataSource);
        Connection result = delegatingDataSource.getConnection();

        // Then
        assertSame(newMockConnection, result);
        verify(newMockDataSource).getConnection();
        verifyNoInteractions(mockDataSource);
    }

    @Test
    @DisplayName("getConnection should propagate SQLException")
    void getConnection_shouldPropagateSQLException() throws SQLException {
        // Given
        SQLException expectedException = new SQLException("Connection failed");
        when(mockDataSource.getConnection()).thenThrow(expectedException);

        // When & Then
        SQLException thrown = assertThrows(SQLException.class, () -> delegatingDataSource.getConnection());
        assertEquals("Connection failed", thrown.getMessage());
    }

    @Test
    @DisplayName("getParentLogger should propagate SQLFeatureNotSupportedException")
    void getParentLogger_shouldPropagateSQLFeatureNotSupportedException() throws SQLFeatureNotSupportedException {
        // Given
        SQLFeatureNotSupportedException expectedException = new SQLFeatureNotSupportedException("Not supported");
        when(mockDataSource.getParentLogger()).thenThrow(expectedException);

        // When & Then
        SQLFeatureNotSupportedException thrown = assertThrows(
                SQLFeatureNotSupportedException.class,
                () -> delegatingDataSource.getParentLogger()
        );
        assertEquals("Not supported", thrown.getMessage());
    }
}
