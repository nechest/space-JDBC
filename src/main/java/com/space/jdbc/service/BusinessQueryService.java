package com.space.jdbc.service;

import com.space.jdbc.config.ConnectionManager;
import com.space.jdbc.model.Report;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BusinessQueryService {
    public List<Report> loadAllReports() throws SQLException {
        return List.of(
                revenueByDirection(),
                flightLoad(),
                ticketsAboveAverage(),
                capsuleClassPopularity(),
                clientsWithoutTickets(),
                preparationProgress(),
                longFlightsResourceReport());
    }

    public Report revenueByDirection() throws SQLException {
        return query("1. Выручка по направлениям", """
                SELECT f.direction, COUNT(*) AS tickets, SUM(t.price) AS revenue,
                       ROUND(AVG(t.price), 2) AS average_price
                FROM space.ticket t
                JOIN space.flight f ON f.id_flight = t.id_flight
                GROUP BY f.direction
                ORDER BY revenue DESC
                """, rs -> "%s | билетов: %d | выручка: %s | средний чек: %s".formatted(
                rs.getString("direction"), rs.getLong("tickets"),
                rs.getBigDecimal("revenue"), rs.getBigDecimal("average_price")));
    }

    public Report flightLoad() throws SQLException {
        return query("2. Загрузка рейсов и кораблей", """
                SELECT f.id_flight, f.direction, s.capacity, s.quantity,
                       COUNT(t.id_ticket) AS tickets
                FROM space.flight f
                JOIN space.ship s ON s.id_ship = f.id_ship
                LEFT JOIN space.ticket t ON t.id_flight = f.id_flight
                GROUP BY f.id_flight, f.direction, s.capacity, s.quantity, f.start_date
                ORDER BY f.start_date
                """, rs -> "%d | %s | вместимость: %s | кораблей: %d | билетов: %d".formatted(
                rs.getInt("id_flight"), rs.getString("direction"),
                rs.getBigDecimal("capacity"), rs.getInt("quantity"), rs.getLong("tickets")));
    }

    public Report ticketsAboveAverage() throws SQLException {
        return query("3. Билеты дороже средней цены", """
                SELECT t.id_ticket, c.fio, f.direction, t.price
                FROM space.ticket t
                JOIN space.client c ON c.id_client = t.id_client
                JOIN space.flight f ON f.id_flight = t.id_flight
                WHERE t.price > (SELECT AVG(price) FROM space.ticket)
                ORDER BY t.price DESC
                """, rs -> "%d | %s | %s | %s".formatted(
                rs.getInt("id_ticket"), rs.getString("fio"),
                rs.getString("direction"), rs.getBigDecimal("price")));
    }

    public Report capsuleClassPopularity() throws SQLException {
        return query("4. Популярность классов капсул", """
                SELECT cc.class_name, COUNT(t.id_ticket) AS tickets,
                       ROUND(AVG(t.price), 2) AS average_price
                FROM space.capsule_class cc
                LEFT JOIN space.capsule c ON c.id_class = cc.id_class
                LEFT JOIN space.ticket t ON t.id_capsule = c.id_capsule
                GROUP BY cc.class_name
                ORDER BY tickets DESC, cc.class_name
                """, rs -> "%s | билетов: %d | средняя цена: %s".formatted(
                rs.getString("class_name"), rs.getLong("tickets"),
                rs.getBigDecimal("average_price")));
    }

    public Report clientsWithoutTickets() throws SQLException {
        Report report = query("5. Клиенты без билетов", """
                SELECT c.id_client, c.fio, c.baggage
                FROM space.client c
                WHERE NOT EXISTS (
                    SELECT 1 FROM space.ticket t WHERE t.id_client = c.id_client
                )
                ORDER BY c.fio
                """, rs -> "%d | %s | багаж: %s".formatted(
                rs.getInt("id_client"), rs.getString("fio"), rs.getBigDecimal("baggage")));
        return report.lines().isEmpty()
                ? new Report(report.title(), List.of("Все клиенты имеют билеты."))
                : report;
    }

    public Report preparationProgress() throws SQLException {
        return query("6. Прогресс подготовки клиентов", """
                SELECT c.fio, COUNT(tr.id_result) AS stages, MAX(tr.date) AS last_date
                FROM space.client c
                LEFT JOIN space.test_result tr ON tr.id_client = c.id_client
                GROUP BY c.id_client, c.fio
                ORDER BY stages DESC, c.fio
                """, rs -> "%s | этапов: %d | последний: %s".formatted(
                rs.getString("fio"), rs.getLong("stages"), rs.getObject("last_date")));
    }

    public Report longFlightsResourceReport() throws SQLException {
        return query("7. Ресурсы длительных рейсов", """
                SELECT f.direction, f.duration, f.food, s.capacity,
                       ROUND(f.food::numeric / f.duration, 3) AS food_per_minute
                FROM space.flight f
                JOIN space.ship s ON s.id_ship = f.id_ship
                WHERE f.duration > 200
                ORDER BY f.duration DESC
                """, rs -> "%s | %d мин | питание: %d | вместимость: %s | питание/мин: %s"
                .formatted(rs.getString("direction"), rs.getInt("duration"),
                        rs.getInt("food"), rs.getBigDecimal("capacity"),
                        rs.getBigDecimal("food_per_minute")));
    }

    private Report query(String title, String sql, RowFormatter formatter) throws SQLException {
        List<String> lines = new ArrayList<>();
        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                lines.add(formatter.format(result));
            }
        }
        return new Report(title, lines);
    }

    @FunctionalInterface
    private interface RowFormatter {
        String format(ResultSet result) throws SQLException;
    }
}
