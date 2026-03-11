package com.nindy.broker.data;

import lombok.Data;

import java.util.UUID;

@Data
public class Transaction {
    
    private final UUID id;
    private final String assetId;
    private final TransactionType type;
    private final double amount;
    private final double price;
    private final long timestamp;
    
    public Transaction(String assetId, TransactionType type, double amount, double price) {
        this.id = UUID.randomUUID();
        this.assetId = assetId;
        this.type = type;
        this.amount = amount;
        this.price = price;
        this.timestamp = System.currentTimeMillis();
    }
    
    public double getTotalCost() {
        return amount * price;
    }
}