package com.space.jdbc.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Flight(
        int id,
        int food,
        String direction,
        int duration,
        OffsetDateTime startDate,
        int shipId,
        BigDecimal shipCapacity) {
}
