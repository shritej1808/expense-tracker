package com.shritej.expensetracker.parser;

import static com.shritej.expensetracker.parser.ParserSupport.*;

import com.shritej.expensetracker.domain.TxType;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class SbiAlertParser implements AlertParser {
    private static final Pattern UPI = Pattern.compile(
            "(?i)A/C\\s*[X*]*(\\d{3,})\\s+(debited|credited)\\s+by\\s+(?:Rs\\.?\\s*)?([\\d,]+(?:\\.\\d+)?)\\s+on\\s+date\\s+(\\d{2}[A-Za-z]{3}\\d{2,4})\\s+(?:trf|transfer)\\s+(?:to|from)\\s+(.*?)\\s+Refno\\s*(\\d+)");
    private static final Pattern STMT = Pattern.compile(
            "(?i)A/c\\s*[X*]*(\\d{3,})\\s+has\\s+a\\s+(debit|credit)\\s+by\\s+transfer\\s+of\\s+Rs\\.?\\s*([\\d,]+(?:\\.\\d+)?)\\s+on\\s+(\\d{2}/\\d{2}/\\d{2,4})(?:.*?(?:Avl\\s*Bal|Balance)\\s*(?:is)?\\s*Rs\\.?\\s*([\\d,]+(?:\\.\\d+)?))?");

    public String bank() { return "SBI"; }

    public Optional<ParsedAlert> parse(String body, LocalDateTime receivedAt) {
        String text = body.replaceAll("\\s+", " ");
        Matcher u = UPI.matcher(text);
        if (u.find()) {
            TxType type = u.group(2).equalsIgnoreCase("debited") ? TxType.DEBIT : TxType.CREDIT;
            return Optional.of(new ParsedAlert(bank(), last4(u.group(1)), type, money(u.group(3)), clean(u.group(5)),
                    when(u.group(4), null, receivedAt), null, u.group(6)));
        }
        Matcher s = STMT.matcher(text);
        if (!s.find()) return Optional.empty();
        TxType type = s.group(2).equalsIgnoreCase("debit") ? TxType.DEBIT : TxType.CREDIT;
        return Optional.of(new ParsedAlert(bank(), last4(s.group(1)), type, money(s.group(3)), null,
                when(s.group(4), null, receivedAt), money(s.group(5)), null));
    }
}
