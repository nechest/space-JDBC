package com.space.jdbc.service;

import com.space.jdbc.dao.ClientDao;
import com.space.jdbc.dao.FlightDao;
import com.space.jdbc.dao.TicketDao;
import com.space.jdbc.model.Client;

import java.math.BigDecimal;
import java.sql.SQLException;

public class CrudService {
    private final ClientDao clientDao = new ClientDao();
    private final FlightDao flightDao = new FlightDao();
    private final TicketDao ticketDao = new TicketDao();

    public void printClients() throws SQLException {
        System.out.println("\n=== Клиенты ===");
        clientDao.findAll().forEach(System.out::println);
    }

    public void printFlights() throws SQLException {
        System.out.println("\n=== Рейсы ===");
        flightDao.findAllWithShip().forEach(System.out::println);
    }

    public void printTickets() throws SQLException {
        System.out.println("\n=== Билеты ===");
        ticketDao.findAllWithDetails().forEach(System.out::println);
    }

    public Client createClient(String fio, BigDecimal baggage) throws SQLException {
        return clientDao.insert(new Client(null, fio, baggage));
    }

    public Client updateClient(int id, String fio, BigDecimal baggage) throws SQLException {
        return clientDao.update(new Client(id, fio, baggage));
    }

    public boolean deleteClient(int id) throws SQLException {
        return clientDao.deleteById(id);
    }

    public int purchaseTicket(int clientId, int flightId, int capsuleId, BigDecimal price)
            throws SQLException {
        return ticketDao.purchaseTicket(clientId, flightId, capsuleId, price);
    }

    public void runCrudDemo() throws SQLException {
        Client created = createClient("JDBC Demo Client", new BigDecimal("12.50"));
        try {
            System.out.println("CREATE: " + created);
            System.out.println("READ:   " + clientDao.findById(created.id()).orElseThrow());
            Client updated = updateClient(
                    created.id(), "JDBC Demo Client", new BigDecimal("15.00"));
            System.out.println("UPDATE: " + updated);
        } finally {
            System.out.println("DELETE: id=" + created.id()
                    + ", success=" + deleteClient(created.id()));
        }
    }
}
