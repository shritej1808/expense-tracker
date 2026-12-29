package com.shritej.expensetracker.parser;

import com.shritej.expensetracker.domain.TxType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ParsedAlert(String bank, String accountLast4, TxType type, BigDecimal amount, String merchant,
                          LocalDateTime occurredAt, BigDecimal balance, String reference) {}
