package com.space.jdbc.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public final class ConnectionManager {
    private static volatile HikariDataSource dataSource;

    private ConnectionManager() {}

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    public static synchronized void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
        dataSource = null;
    }

    private static HikariDataSource getDataSource() {
        HikariDataSource current = dataSource;
        if (current == null || current.isClosed()) {
            synchronized (ConnectionManager.class) {
                current = dataSource;
                if (current == null || current.isClosed()) {
                    dataSource = createDataSource();
                }
            }
        }
        return dataSource;
    }

    private static HikariDataSource createDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(DatabaseConfig.get("db.url"));
        config.setUsername(DatabaseConfig.get("db.user"));
        config.setPassword(DatabaseConfig.get("db.password"));
        config.setMaximumPoolSize(DatabaseConfig.getInt("db.pool.maximumPoolSize"));
        config.setMinimumIdle(DatabaseConfig.getInt("db.pool.minimumIdle"));
        config.setIdleTimeout(DatabaseConfig.getLong("db.pool.idleTimeout"));
        config.setMaxLifetime(DatabaseConfig.getLong("db.pool.maxLifetime"));
        config.setPoolName("space-jdbc-pool");
        return new HikariDataSource(config);
    }
}
