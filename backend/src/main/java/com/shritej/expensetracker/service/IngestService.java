package com.shritej.expensetracker.service;

import com.shritej.expensetracker.domain.Transaction;
import com.shritej.expensetracker.domain.TransactionRepository;
import com.shritej.expensetracker.parser.AlertParserRegistry;
import com.shritej.expensetracker.parser.ParsedAlert;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class IngestService {
    private final AlertParserRegistry parsers;
    private final Categoriser categoriser;
    private final TransactionRepository repo;

    public IngestService(AlertParserRegistry parsers, Categoriser categoriser, TransactionRepository repo) {
        this.parsers = parsers;
        this.categoriser = categoriser;
        this.repo = repo;
    }

    public Optional<Transaction> ingest(String body, String source, LocalDateTime receivedAt) {
        Optional<ParsedAlert> parsed = parsers.parse(body, receivedAt);
        if (parsed.isEmpty()) return Optional.empty();
        ParsedAlert a = parsed.get();
        String key = hash(a.bank(), a.accountLast4(), a.type().name(), a.amount().toPlainString(),
                a.reference() != null ? a.reference() : a.occurredAt().toString());
        if (repo.existsByDedupeKey(key)) return Optional.empty();
        Transaction t = new Transaction();
        t.setBank(a.bank());
        t.setAccountLast4(a.accountLast4());
        t.setType(a.type());
        t.setAmount(a.amount());
        t.setMerchant(a.merchant());
        t.setCategory(categoriser.categorise(a.merchant()));
        t.setOccurredAt(a.occurredAt());
        t.setBalance(a.balance());
        t.setReference(a.reference());
        t.setSource(source);
        t.setDedupeKey(key);
        return Optional.of(repo.save(t));
    }

    static String hash(String... parts) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(String.join("|", parts).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
