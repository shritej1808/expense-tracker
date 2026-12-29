package com.shritej.expensetracker.parser;

import static com.shritej.expensetracker.parser.ParserSupport.*;

import com.shritej.expensetracker.domain.TxType;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class AxisAlertParser implements AlertParser {
    private static final Pattern ACCOUNT = Pattern.compile(
            "(?i)INR\\s*([\\d,]+(?:\\.\\d+)?)\\s+(debited|credited)\\s+(?:from|to)?\\s*A/c\\s*(?:no\\.?)?\\s*[X*]*(\\d{4})\\s+"
                    + "(\\d{2}-\\d{2}-\\d{2,4})(?:,?\\s*(\\d{2}:\\d{2}:\\d{2}))?\\s*(?:(?:UPI|IMPS|NEFT)/[A-Z0-9]+/)?(\\d{6,})?/?(.*?)(?:\\s*Avl\\s*Bal|\\s*Not you|$)");
    private static final Pattern BAL = Pattern.compile("(?i)Avl\\s*Bal\\s*(?:INR|Rs\\.?)\\s*([\\d,]+(?:\\.\\d+)?)");
    private static final Pattern CARD = Pattern.compile(
            "(?i)(Spent|Credited)\\s+Card\\s*no\\.?\\s*[X*]*(\\d{4})\\s+INR\\s*([\\d,]+(?:\\.\\d+)?)\\s+(\\d{2}-\\d{2}-\\d{2,4})\\s+(\\d{2}:\\d{2}:\\d{2})\\s+(.*?)(?:\\s*Avl\\s*Lmt|\\s*Not you|$)");

    public String bank() { return "AXIS"; }

    public Optional<ParsedAlert> parse(String body, LocalDateTime receivedAt) {
        String text = body.replaceAll("\\s+", " ");
        Matcher card = CARD.matcher(text);
        if (card.find()) {
            TxType type = card.group(1).equalsIgnoreCase("Spent") ? TxType.DEBIT : TxType.CREDIT;
            return Optional.of(new ParsedAlert(bank(), card.group(2), type, money(card.group(3)), clean(card.group(6)),
                    when(card.group(4), card.group(5), receivedAt), null, null));
        }
        Matcher m = ACCOUNT.matcher(text);
        if (!m.find()) return Optional.empty();
        Matcher bal = BAL.matcher(text);
        TxType type = m.group(2).equalsIgnoreCase("debited") ? TxType.DEBIT : TxType.CREDIT;
        return Optional.of(new ParsedAlert(bank(), m.group(3), type, money(m.group(1)), clean(m.group(7)),
                when(m.group(4), m.group(5), receivedAt), bal.find() ? money(bal.group(1)) : null, m.group(6)));
    }
}
