package com.shritej.expensetracker.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String bank;
    private String accountLast4;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TxType type;
    @Column(nullable = false) private BigDecimal amount;
    private String merchant;
    @Column(nullable = false) private String category;
    @Column(nullable = false) private LocalDateTime occurredAt;
    private BigDecimal balance;
    private String reference;
    @Column(nullable = false) private String source;
    @Column(nullable = false, unique = true) private String dedupeKey;

    public Long getId() { return id; }
    public String getBank() { return bank; }
    public void setBank(String v) { bank = v; }
    public String getAccountLast4() { return accountLast4; }
    public void setAccountLast4(String v) { accountLast4 = v; }
    public TxType getType() { return type; }
    public void setType(TxType v) { type = v; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal v) { amount = v; }
    public String getMerchant() { return merchant; }
    public void setMerchant(String v) { merchant = v; }
    public String getCategory() { return category; }
    public void setCategory(String v) { category = v; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(LocalDateTime v) { occurredAt = v; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal v) { balance = v; }
    public String getReference() { return reference; }
    public void setReference(String v) { reference = v; }
    public String getSource() { return source; }
    public void setSource(String v) { source = v; }
    public String getDedupeKey() { return dedupeKey; }
    public void setDedupeKey(String v) { dedupeKey = v; }
}
