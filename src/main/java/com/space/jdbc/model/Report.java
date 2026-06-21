package com.space.jdbc.model;

import java.util.List;

public record Report(String title, List<String> lines) {
    public Report {
        lines = List.copyOf(lines);
    }
}
