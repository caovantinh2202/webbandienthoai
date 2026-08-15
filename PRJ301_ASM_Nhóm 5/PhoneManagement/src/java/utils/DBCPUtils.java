package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DBCPUtils {

    private static final Logger LOGGER = Logger.getLogger(DBCPUtils.class.getName());
    private static final int DEFAULT_INITIAL_SIZE = 3;
    private static final int DEFAULT_MAX_SIZE = 20;
    private static final long DEFAULT_TIMEOUT_MILLIS = 10_000L;

    private static volatile ConnectionPool pool;

    private DBCPUtils() {
    }

    public static Connection getConnection() throws SQLException {
        ConnectionPool currentPool = pool;
        if (currentPool == null) {
            synchronized (DBCPUtils.class) {
                currentPool = pool;
                if (currentPool == null) {
                    currentPool = createPool();
                    pool = currentPool;
                }
            }
        }
        return currentPool.borrowConnection();
    }

    private static ConnectionPool createPool() throws SQLException {
        Properties properties = loadProperties();
        String user = properties.getProperty("userID");
        String pass = properties.getProperty("password");
        String url = properties.getProperty("url");
        int initialSize = intProperty(properties, "poolInitialSize", DEFAULT_INITIAL_SIZE);
        int maxSize = intProperty(properties, "poolMaxSize", DEFAULT_MAX_SIZE);
        long timeoutMillis = longProperty(properties, "poolCheckoutTimeoutMillis", DEFAULT_TIMEOUT_MILLIS);

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("SQL Server JDBC Driver is not available", ex);
        }

        return new ConnectionPool(url, user, pass, initialSize, maxSize, timeoutMillis);
    }

    private static Properties loadProperties() throws SQLException {
        Properties properties = new Properties();
        try (InputStream inputStream = getConnectionConfig()) {
            properties.load(inputStream);
        } catch (IOException ex) {
            throw new SQLException("Cannot load ConnectDB.properties", ex);
        }
        return properties;
    }

    private static InputStream getConnectionConfig() throws IOException {
        ClassLoader classLoader = DBCPUtils.class.getClassLoader();
        InputStream inputStream = classLoader.getResourceAsStream("../ConnectDB.properties");
        if (inputStream != null) {
            return inputStream;
        }

        inputStream = classLoader.getResourceAsStream("ConnectDB.properties");
        if (inputStream != null) {
            return inputStream;
        }

        inputStream = classLoader.getResourceAsStream("WEB-INF/ConnectDB.properties");
        if (inputStream != null) {
            return inputStream;
        }

        try {
            Path classPath = Paths.get(DBCPUtils.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path webInfConfig = classPath.getParent().resolve("ConnectDB.properties");
            if (Files.exists(webInfConfig)) {
                return new FileInputStream(webInfConfig.toFile());
            }
        } catch (URISyntaxException ex) {
            LOGGER.log(Level.SEVERE, null, ex);
        }

        return new FileInputStream("web/WEB-INF/ConnectDB.properties");
    }

    private static int intProperty(Properties properties, String name, int defaultValue) {
        try {
            return Math.max(1, Integer.parseInt(properties.getProperty(name, String.valueOf(defaultValue)).trim()));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private static long longProperty(Properties properties, String name, long defaultValue) {
        try {
            return Math.max(1L, Long.parseLong(properties.getProperty(name, String.valueOf(defaultValue)).trim()));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private static final class ConnectionPool {

        private final String url;
        private final String user;
        private final String pass;
        private final int maxSize;
        private final long timeoutMillis;
        private final ArrayBlockingQueue<Connection> idleConnections;
        private final AtomicInteger totalConnections = new AtomicInteger();

        private ConnectionPool(String url, String user, String pass, int initialSize, int maxSize, long timeoutMillis)
                throws SQLException {
            this.url = url;
            this.user = user;
            this.pass = pass;
            this.maxSize = Math.max(initialSize, maxSize);
            this.timeoutMillis = timeoutMillis;
            this.idleConnections = new ArrayBlockingQueue<>(this.maxSize);

            for (int i = 0; i < initialSize; i++) {
                idleConnections.offer(createPhysicalConnection());
                totalConnections.incrementAndGet();
            }
        }

        private Connection borrowConnection() throws SQLException {
            Connection physical = idleConnections.poll();
            if (isUsable(physical)) {
                return wrap(physical);
            }
            discard(physical);

            while (totalConnections.get() < maxSize) {
                if (totalConnections.incrementAndGet() <= maxSize) {
                    try {
                        return wrap(createPhysicalConnection());
                    } catch (SQLException ex) {
                        totalConnections.decrementAndGet();
                        throw ex;
                    }
                }
                totalConnections.decrementAndGet();
            }

            try {
                physical = idleConnections.poll(timeoutMillis, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new SQLException("Interrupted while waiting for a database connection", ex);
            }

            if (!isUsable(physical)) {
                discard(physical);
                throw new SQLException("No database connection available in pool");
            }
            return wrap(physical);
        }

        private Connection createPhysicalConnection() throws SQLException {
            return DriverManager.getConnection(url, user, pass);
        }

        private boolean isUsable(Connection connection) {
            try {
                return connection != null && !connection.isClosed() && connection.isValid(2);
            } catch (SQLException ex) {
                return false;
            }
        }

        private Connection wrap(Connection physical) {
            InvocationHandler handler = new PooledConnectionHandler(this, physical);
            return (Connection) Proxy.newProxyInstance(
                    DBCPUtils.class.getClassLoader(),
                    new Class<?>[]{Connection.class},
                    handler);
        }

        private void release(Connection physical) {
            if (!isUsable(physical)) {
                discard(physical);
                return;
            }
            try {
                if (!physical.getAutoCommit()) {
                    physical.rollback();
                    physical.setAutoCommit(true);
                }
                if (physical.isReadOnly()) {
                    physical.setReadOnly(false);
                }
                physical.clearWarnings();
                if (!idleConnections.offer(physical)) {
                    discard(physical);
                }
            } catch (SQLException ex) {
                discard(physical);
            }
        }

        private void discard(Connection physical) {
            if (physical == null) {
                return;
            }
            try {
                physical.close();
            } catch (SQLException ignored) {
                // Ignore close failure while shrinking the pool.
            } finally {
                totalConnections.decrementAndGet();
            }
        }
    }

    private static final class PooledConnectionHandler implements InvocationHandler {

        private final ConnectionPool pool;
        private final Connection physical;
        private boolean closed;

        private PooledConnectionHandler(ConnectionPool pool, Connection physical) {
            this.pool = pool;
            this.physical = physical;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if ("close".equals(name)) {
                if (!closed) {
                    closed = true;
                    pool.release(physical);
                }
                return null;
            }
            if ("isClosed".equals(name)) {
                return closed || physical.isClosed();
            }
            if ("unwrap".equals(name)) {
                Class<?> type = (Class<?>) args[0];
                if (type.isInstance(physical)) {
                    return type.cast(physical);
                }
            }
            if ("isWrapperFor".equals(name)) {
                Class<?> type = (Class<?>) args[0];
                return type.isInstance(physical);
            }
            if (closed) {
                throw new SQLException("Connection is already closed");
            }
            try {
                return method.invoke(physical, args);
            } catch (InvocationTargetException ex) {
                throw ex.getTargetException();
            }
        }
    }
}
