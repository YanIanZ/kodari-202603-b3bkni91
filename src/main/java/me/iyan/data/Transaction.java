package me.iyan.data;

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
    private final double profitLoss;
    private final UUID playerId;
    
    public Transaction(UUID playerId, String assetId, TransactionType type, double amount, double price, double profitLoss) {
        this.id = UUID.randomUUID();
        this.playerId = playerId;
        this.assetId = assetId;
        this.type = type;
        this.amount = amount;
        this.price = price;
        this.profitLoss = profitLoss;
        this.timestamp = System.currentTimeMillis();
    }
    
    public double getTotalCost() {
        return amount * price;
    }
}