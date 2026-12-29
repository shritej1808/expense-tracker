package com.shritej.expensetracker.parser;

import static com.shritej.expensetracker.parser.ParserSupport.*;

import com.shritej.expensetracker.domain.TxType;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class BobAlertParser implements AlertParser {
    private static final Pattern P = Pattern.compile(
            "(?i)Rs\\.?\\s*([\\d,]+(?:\\.\\d+)?)\\s+(Dr|Cr)\\.?\\s+(?:to|from)\\s+A/c\\s*[X*]*(\\d{4})\\s+on\\s+(\\d{2}-\\d{2}-\\d{2,4})\\s+(?:by\\s+)?(?:(?:UPI|IMPS|NEFT)/(\\d+)/)?(.*?)(?:\\.?\\s*Avl\\s*Bal|\\s*-\\s*Bank of Baroda|$)");
    private static final Pattern BAL = Pattern.compile("(?i)Avl\\s*Bal\\s*Rs\\.?\\s*([\\d,]+(?:\\.\\d+)?)");

    public String bank() { return "BOB"; }

    public Optional<ParsedAlert> parse(String body, LocalDateTime receivedAt) {
        String text = body.replaceAll("\\s+", " ");
        Matcher m = P.matcher(text);
        if (!m.find()) return Optional.empty();
        Matcher bal = BAL.matcher(text);
        TxType type = m.group(2).equalsIgnoreCase("Dr") ? TxType.DEBIT : TxType.CREDIT;
        return Optional.of(new ParsedAlert(bank(), m.group(3), type, money(m.group(1)), clean(m.group(6)),
                when(m.group(4), null, receivedAt), bal.find() ? money(bal.group(1)) : null, m.group(5)));
    }
}
