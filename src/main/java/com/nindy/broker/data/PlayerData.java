package com.nindy.broker.data;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class PlayerData {
    
    private final UUID uuid;
    private double balance;
    private double totalProfit;
    private double totalLoss;
    private int totalTrades;
    private List<Position> positions;
    private List<Transaction> transactionHistory;
    
    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.balance = 0.0;
        this.totalProfit = 0.0;
        this.totalLoss = 0.0;
        this.totalTrades = 0;
        this.positions = new ArrayList<>();
        this.transactionHistory = new ArrayList<>();
    }
    
    public void addPosition(Position position) {
        positions.add(position);
    }
    
    public void removePosition(Position position) {
        positions.remove(position);
    }
    
    public Position getPosition(String assetId) {
        return positions.stream()
            .filter(pos -> pos.getAssetId().equals(assetId))
            .findFirst()
            .orElse(null);
    }
    
    public void addTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
        if (transactionHistory.size() > 100) {
            transactionHistory.remove(0);
        }
    }
    
    public void addProfit(double amount) {
        totalProfit += amount;
        balance += amount;
    }
    
    public void addLoss(double amount) {
        totalLoss += amount;
        balance -= amount;
    }
}