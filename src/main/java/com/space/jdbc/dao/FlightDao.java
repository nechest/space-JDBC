package com.space.jdbc.dao;

import com.space.jdbc.config.ConnectionManager;
import com.space.jdbc.model.Flight;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FlightDao {
    public List<Flight> findAllWithShip() throws SQLException {
        String sql = """
                SELECT f.id_flight, f.food, f.direction, f.duration, f.start_date,
                       f.id_ship, s.capacity
                FROM space.flight f
                JOIN space.ship s ON s.id_ship = f.id_ship
                ORDER BY f.start_date
                """;
        List<Flight> flights = new ArrayList<>();
        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                flights.add(new Flight(
                        result.getInt("id_flight"),
                        result.getInt("food"),
                        result.getString("direction"),
                        result.getInt("duration"),
                        result.getObject("start_date", java.time.OffsetDateTime.class),
                        result.getInt("id_ship"),
                        result.getBigDecimal("capacity")));
            }
        }
        return flights;
    }
}
