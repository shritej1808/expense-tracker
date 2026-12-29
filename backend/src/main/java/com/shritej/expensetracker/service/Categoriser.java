package com.shritej.expensetracker.service;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class Categoriser {
    private static final Map<String, String[]> RULES = new LinkedHashMap<>();
    static {
        RULES.put("Food", new String[]{"swiggy", "zomato", "restaurant", "cafe", "dominos", "mcdonald", "kfc", "bakery"});
        RULES.put("Groceries", new String[]{"bigbasket", "blinkit", "zepto", "dmart", "instamart", "grocer", "supermarket"});
        RULES.put("Transport", new String[]{"uber", "ola", "rapido", "irctc", "metro", "redbus", "petrol", "fuel", "fastag"});
        RULES.put("Shopping", new String[]{"amazon", "flipkart", "myntra", "ajio", "meesho"});
        RULES.put("Bills", new String[]{"electricity", "bescom", "airtel", "jio", "vodafone", "broadband", "recharge", "insurance"});
        RULES.put("Entertainment", new String[]{"netflix", "spotify", "hotstar", "bookmyshow", "prime video", "youtube"});
        RULES.put("Health", new String[]{"pharmacy", "apollo", "hospital", "medplus", "1mg", "clinic"});
        RULES.put("Salary", new String[]{"salary", "payroll"});
    }

    public String categorise(String merchant) {
        if (merchant == null) return "Uncategorised";
        String m = merchant.toLowerCase();
        return RULES.entrySet().stream()
                .filter(e -> java.util.Arrays.stream(e.getValue()).anyMatch(m::contains))
                .map(Map.Entry::getKey).findFirst().orElse("Uncategorised");
    }
}
