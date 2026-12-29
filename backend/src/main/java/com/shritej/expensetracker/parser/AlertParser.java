package com.shritej.expensetracker.parser;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AlertParser {
    String bank();
    Optional<ParsedAlert> parse(String body, LocalDateTime receivedAt);
}
