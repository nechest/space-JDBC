package com.space.jdbc.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Ticket(
        int id,
        BigDecimal price,
        OffsetDateTime purchaseDate,
        int clientId,
        String clientName,
        int flightId,
        String direction,
        int capsuleId,
        String capsuleClass) {
}
