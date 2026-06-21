package com.space.jdbc;

import com.space.jdbc.config.ConnectionManager;
import com.space.jdbc.dao.ClientDao;
import com.space.jdbc.model.Client;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ClientDaoIT {
    @AfterAll
    static void closePool() {
        ConnectionManager.close();
    }

    @Test
    void performsCompleteClientCrudCycle() throws Exception {
        ClientDao dao = new ClientDao();
        int id = 0;
        try {
            Client created = dao.insert(new Client(null, "JDBC Test Client", new BigDecimal("11.50")));
            id = created.id();
            assertTrue(id > 0);
            assertEquals("JDBC Test Client", dao.findById(id).orElseThrow().fio());

            Client updated = dao.update(new Client(id, "JDBC Updated Client", new BigDecimal("13.25")));
            assertEquals(new BigDecimal("13.25"), updated.baggage());
            assertEquals("JDBC Updated Client", dao.findById(id).orElseThrow().fio());

            assertTrue(dao.deleteById(id));
            assertTrue(dao.findById(id).isEmpty());
            id = 0;
        } finally {
            if (id > 0) {
                dao.deleteById(id);
            }
        }
    }
}
