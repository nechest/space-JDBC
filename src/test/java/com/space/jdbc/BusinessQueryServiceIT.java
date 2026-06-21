package com.space.jdbc;

import com.space.jdbc.config.ConnectionManager;
import com.space.jdbc.service.BusinessQueryService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BusinessQueryServiceIT {
    @AfterAll
    static void closePool() {
        ConnectionManager.close();
    }

    @Test
    void executesAllSevenBusinessReports() throws Exception {
        var reports = new BusinessQueryService().loadAllReports();
        assertEquals(7, reports.size());
        reports.forEach(report -> assertFalse(report.lines().isEmpty()));
    }
}
