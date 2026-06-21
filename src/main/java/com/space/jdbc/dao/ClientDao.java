package com.space.jdbc.dao;

import com.space.jdbc.config.ConnectionManager;
import com.space.jdbc.model.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDao {
    public List<Client> findAll() throws SQLException {
        String sql = "SELECT id_client, fio, baggage FROM space.client ORDER BY id_client";
        List<Client> clients = new ArrayList<>();
        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                clients.add(map(result));
            }
        }
        return clients;
    }

    public Optional<Client> findById(int id) throws SQLException {
        String sql = "SELECT id_client, fio, baggage FROM space.client WHERE id_client = ?";
        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public Client insert(Client client) throws SQLException {
        String sql = "INSERT INTO space.client (fio, baggage) VALUES (?, ?)";
        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, client.fio());
            statement.setBigDecimal(2, client.baggage());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Не удалось получить id клиента");
                }
                return new Client(keys.getInt(1), client.fio(), client.baggage());
            }
        }
    }

    public Client update(Client client) throws SQLException {
        if (client.id() == null) {
            throw new IllegalArgumentException("Для UPDATE нужен id клиента");
        }
        String sql = "UPDATE space.client SET fio = ?, baggage = ? WHERE id_client = ?";
        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, client.fio());
            statement.setBigDecimal(2, client.baggage());
            statement.setInt(3, client.id());
            if (statement.executeUpdate() == 0) {
                throw new SQLException("Клиент не найден: " + client.id());
            }
            return client;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM space.client WHERE id_client = ?";
        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private Client map(ResultSet result) throws SQLException {
        return new Client(
                result.getInt("id_client"),
                result.getString("fio"),
                result.getBigDecimal("baggage"));
    }
}
