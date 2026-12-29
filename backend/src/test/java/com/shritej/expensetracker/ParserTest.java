package com.shritej.expensetracker;

import static org.assertj.core.api.Assertions.assertThat;

import com.shritej.expensetracker.domain.TxType;
import com.shritej.expensetracker.parser.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ParserTest {
    private final LocalDateTime now = LocalDateTime.of(2026, 1, 12, 9, 0);

    @Test
    void axisUpiDebit() {
        var a = new AxisAlertParser().parse("INR 500.00 debited A/c no. XX1234 12-01-26, 14:22:10 UPI/P2M/123456789012/SWIGGY Avl Bal INR 10,000.50", now).orElseThrow();
        assertThat(a.type()).isEqualTo(TxType.DEBIT);
        assertThat(a.amount()).isEqualByComparingTo("500.00");
        assertThat(a.accountLast4()).isEqualTo("1234");
        assertThat(a.merchant()).isEqualTo("SWIGGY");
        assertThat(a.balance()).isEqualByComparingTo("10000.50");
        assertThat(a.occurredAt()).isEqualTo(LocalDateTime.of(2026, 1, 12, 14, 22, 10));
    }

    @Test
    void axisCardSpend() {
        var a = new AxisAlertParser().parse("Spent Card no. XX9876 INR 1,299 12-01-26 18:05:33 AMAZON Avl Lmt INR 50000", now).orElseThrow();
        assertThat(a.amount()).isEqualByComparingTo(new BigDecimal("1299"));
        assertThat(a.merchant()).isEqualTo("AMAZON");
    }

    @Test
    void sbiUpiDebit() {
        var a = new SbiAlertParser().parse("Dear UPI user A/C X1234 debited by 250.0 on date 12Jan26 trf to ZOMATO Refno 987654321098. If not you, call 1800", now).orElseThrow();
        assertThat(a.type()).isEqualTo(TxType.DEBIT);
        assertThat(a.merchant()).isEqualTo("ZOMATO");
        assertThat(a.reference()).isEqualTo("987654321098");
        assertThat(a.occurredAt().toLocalDate()).isEqualTo(now.toLocalDate());
    }

    @Test
    void sbiCredit() {
        var a = new SbiAlertParser().parse("Dear UPI user A/C X1234 credited by 5000 on date 12Jan26 trf from RAHUL Refno 111222333444", now).orElseThrow();
        assertThat(a.type()).isEqualTo(TxType.CREDIT);
    }

    @Test
    void bobDebit() {
        var a = new BobAlertParser().parse("Rs.750.00 Dr. to A/c XX4321 on 12-01-26 by UPI/123456789012/Uber. Avl Bal Rs.8,250.00 -Bank of Baroda", now).orElseThrow();
        assertThat(a.amount()).isEqualByComparingTo("750.00");
        assertThat(a.merchant()).isEqualTo("Uber");
        assertThat(a.balance()).isEqualByComparingTo("8250.00");
    }

    @Test
    void unrelatedTextIgnored() {
        assertThat(new AlertParserRegistry(java.util.List.of(new AxisAlertParser(), new SbiAlertParser(), new BobAlertParser()))
                .parse("Your OTP is 123456", now)).isEmpty();
    }
}
