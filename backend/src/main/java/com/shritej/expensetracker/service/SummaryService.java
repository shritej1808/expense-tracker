package com.shritej.expensetracker.service;

import com.shritej.expensetracker.domain.Transaction;
import com.shritej.expensetracker.domain.TransactionRepository;
import com.shritej.expensetracker.domain.TxType;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class SummaryService {
    public record Summary(String month, BigDecimal spent, BigDecimal income, BigDecimal net, int count,
                          Map<String, BigDecimal> byCategory, Map<String, BigDecimal> byBank) {}

    private final TransactionRepository repo;

    public SummaryService(TransactionRepository repo) { this.repo = repo; }

    public List<Transaction> forMonth(YearMonth ym) {
        return repo.findByOccurredAtBetweenOrderByOccurredAtDesc(ym.atDay(1).atStartOfDay(), ym.plusMonths(1).atDay(1).atStartOfDay());
    }

    public Summary summarise(YearMonth ym) {
        List<Transaction> txs = forMonth(ym);
        BigDecimal spent = sum(txs, TxType.DEBIT), income = sum(txs, TxType.CREDIT);
        Map<String, BigDecimal> cat = txs.stream().filter(t -> t.getType() == TxType.DEBIT)
                .collect(Collectors.groupingBy(Transaction::getCategory, TreeMap::new, Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
        Map<String, BigDecimal> bank = txs.stream().filter(t -> t.getType() == TxType.DEBIT)
                .collect(Collectors.groupingBy(Transaction::getBank, TreeMap::new, Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
        return new Summary(ym.toString(), spent, income, income.subtract(spent), txs.size(), cat, bank);
    }

    private static BigDecimal sum(List<Transaction> txs, TxType type) {
        return txs.stream().filter(t -> t.getType() == type).map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
