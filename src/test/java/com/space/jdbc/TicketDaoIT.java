package com.space.jdbc;

import com.space.jdbc.config.ConnectionManager;
import com.space.jdbc.dao.TicketDao;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketDaoIT {
    @AfterAll
    static void closePool() {
        ConnectionManager.close();
    }

    @Test
    void readsTicketsWithJoinedDetails() throws Exception {
        assertFalse(new TicketDao().findAllWithDetails().isEmpty());
    }

    @Test
    void rejectsAlreadyBookedCapsuleForFlight() {
        TicketDao dao = new TicketDao();
        assertThrows(SQLException.class,
                () -> dao.purchaseTicket(1, 1, 1, new BigDecimal("1500.00")));
    }
}
