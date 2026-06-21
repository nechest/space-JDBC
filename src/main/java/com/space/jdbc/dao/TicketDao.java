package com.space.jdbc.dao;

import com.space.jdbc.config.ConnectionManager;
import com.space.jdbc.model.Ticket;

import java.math.BigDecimal;
import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

public class TicketDao {
    public List<Ticket> findAllWithDetails() throws SQLException {
        String sql = """
                SELECT t.id_ticket, t.price, t.purchase_date,
                       c.id_client, c.fio,
                       f.id_flight, f.direction,
                       cp.id_capsule, cc.class_name
                FROM space.ticket t
                JOIN space.client c ON c.id_client = t.id_client
                JOIN space.flight f ON f.id_flight = t.id_flight
                JOIN space.capsule cp ON cp.id_capsule = t.id_capsule
                JOIN space.capsule_class cc ON cc.id_class = cp.id_class
                ORDER BY t.id_ticket
                """;
        List<Ticket> tickets = new ArrayList<>();
        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                tickets.add(new Ticket(
                        result.getInt("id_ticket"),
                        result.getBigDecimal("price"),
                        result.getObject("purchase_date", OffsetDateTime.class),
                        result.getInt("id_client"),
                        result.getString("fio"),
                        result.getInt("id_flight"),
                        result.getString("direction"),
                        result.getInt("id_capsule"),
                        result.getString("class_name")));
            }
        }
        return tickets;
    }

    public int purchaseTicket(int clientId, int flightId, int capsuleId, BigDecimal price)
            throws SQLException {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
        Connection connection = ConnectionManager.getConnection();
        boolean previousAutoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);
            int flightShip = findRequiredId(connection,
                    "SELECT id_ship FROM space.flight WHERE id_flight = ?", flightId, "Рейс");
            int capsuleShip = findRequiredId(connection,
                    "SELECT id_ship FROM space.capsule WHERE id_capsule = ? FOR UPDATE",
                    capsuleId, "Капсула");
            findRequiredId(connection,
                    "SELECT id_client FROM space.client WHERE id_client = ?", clientId, "Клиент");

            if (flightShip != capsuleShip) {
                throw new SQLException("Капсула принадлежит другому кораблю");
            }
            if (isOccupied(connection, flightId, capsuleId)) {
                throw new SQLException("Капсула уже продана на этот рейс");
            }

            String insert = """
                    INSERT INTO space.ticket (price, purchase_date, id_client, id_flight, id_capsule)
                    VALUES (?, CURRENT_TIMESTAMP, ?, ?, ?)
                    """;
            try (PreparedStatement statement = connection.prepareStatement(
                    insert, Statement.RETURN_GENERATED_KEYS)) {
                statement.setBigDecimal(1, price);
                statement.setInt(2, clientId);
                statement.setInt(3, flightId);
                statement.setInt(4, capsuleId);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Не удалось получить id билета");
                    }
                    int id = keys.getInt(1);
                    connection.commit();
                    return id;
                }
            }
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
            connection.close();
        }
    }

    private int findRequiredId(
            Connection connection, String sql, int id, String entityName) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException(entityName + " не найден: " + id);
                }
                return result.getInt(1);
            }
        }
    }

    private boolean isOccupied(Connection connection, int flightId, int capsuleId)
            throws SQLException {
        String sql = """
                SELECT EXISTS (
                    SELECT 1 FROM space.ticket
                    WHERE id_flight = ? AND id_capsule = ?
                )
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, flightId);
            statement.setInt(2, capsuleId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }
}
