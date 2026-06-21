package com.space.jdbc.model;

import java.math.BigDecimal;

public record Client(Integer id, String fio, BigDecimal baggage) {
    public Client {
        if (fio == null || fio.isBlank()) {
            throw new IllegalArgumentException("ФИО не должно быть пустым");
        }
        if (baggage != null && baggage.signum() < 0) {
            throw new IllegalArgumentException("Багаж не может быть отрицательным");
        }
    }
}
