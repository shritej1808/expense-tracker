package com.shritej.expensetracker.parser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Locale;

final class ParserSupport {
    private ParserSupport() {}

    static final DateTimeFormatter DATE = new DateTimeFormatterBuilder().parseCaseInsensitive()
            .appendPattern("[dd-MM-yy][dd-MM-yyyy][dd/MM/yy][dd/MM/yyyy][ddMMMyy][dd-MMM-yy][dd-MMM-yyyy]")
            .toFormatter(Locale.ENGLISH);

    static BigDecimal money(String s) {
        return s == null ? null : new BigDecimal(s.replace(",", ""));
    }

    static String last4(String account) {
        return account == null || account.length() < 4 ? account : account.substring(account.length() - 4);
    }

    static LocalDateTime when(String date, String time, LocalDateTime fallback) {
        try {
            LocalDate d = LocalDate.parse(date, DATE);
            return d.atTime(time == null ? LocalTime.MIDNIGHT : LocalTime.parse(time));
        } catch (Exception e) {
            return fallback;
        }
    }

    static String clean(String s) {
        return s == null ? null : s.replaceAll("\\s+", " ").replaceAll("[.\\s-]+$", "").trim();
    }
}
