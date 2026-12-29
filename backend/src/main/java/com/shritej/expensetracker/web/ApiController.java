package com.shritej.expensetracker.web;

import com.shritej.expensetracker.domain.Transaction;
import com.shritej.expensetracker.domain.TransactionRepository;
import com.shritej.expensetracker.service.IngestService;
import com.shritej.expensetracker.service.SummaryService;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    public record AlertRequest(@NotBlank String body, String source, LocalDateTime receivedAt) {}

    private final IngestService ingest;
    private final SummaryService summary;
    private final TransactionRepository repo;

    public ApiController(IngestService ingest, SummaryService summary, TransactionRepository repo) {
        this.ingest = ingest;
        this.summary = summary;
        this.repo = repo;
    }

    @PostMapping("/ingest/alert")
    public ResponseEntity<?> alert(@RequestBody AlertRequest r) {
        var tx = ingest.ingest(r.body(), r.source() == null ? "API" : r.source(),
                r.receivedAt() == null ? LocalDateTime.now() : r.receivedAt());
        return tx.<ResponseEntity<?>>map(t -> ResponseEntity.status(201).body(t))
                .orElseGet(() -> ResponseEntity.ok(Map.of("status", "ignored (unrecognised or duplicate)")));
    }

    @GetMapping("/transactions")
    public List<Transaction> transactions(@RequestParam(required = false) String month) {
        return summary.forMonth(month == null ? YearMonth.now() : YearMonth.parse(month));
    }

    @GetMapping("/summary")
    public SummaryService.Summary summary(@RequestParam(required = false) String month) {
        return summary.summarise(month == null ? YearMonth.now() : YearMonth.parse(month));
    }

    @PatchMapping("/transactions/{id}/category")
    public ResponseEntity<Transaction> recategorise(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return repo.findById(id).map(t -> {
            t.setCategory(body.get("category"));
            return ResponseEntity.ok(repo.save(t));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/data")
    public Map<String, String> deleteAll() {
        repo.deleteAll();
        return Map.of("status", "all transactions deleted");
    }
}
