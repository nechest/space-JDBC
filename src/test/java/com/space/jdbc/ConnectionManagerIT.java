package com.space.jdbc;

import com.space.jdbc.config.ConnectionManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConnectionManagerIT {
    @AfterAll
    static void closePool() {
        ConnectionManager.close();
    }

    @Test
    void connectsToPostgresDatabaseAndSpaceSchema() throws Exception {
        try (Connection connection = ConnectionManager.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT current_database(), to_regnamespace('space') IS NOT NULL")) {
            result.next();
            assertEquals("postgres", result.getString(1));
            assertEquals(true, result.getBoolean(2));
        }
    }
}
