package com.shritej.expensetracker.parser;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class AlertParserRegistry {
    private final List<AlertParser> parsers;

    public AlertParserRegistry(List<AlertParser> parsers) { this.parsers = parsers; }

    public Optional<ParsedAlert> parse(String body, LocalDateTime receivedAt) {
        return parsers.stream().map(p -> p.parse(body, receivedAt)).flatMap(Optional::stream).findFirst();
    }
}
