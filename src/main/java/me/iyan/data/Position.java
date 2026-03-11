package me.iyan.data;

import lombok.Data;

import java.util.UUID;

@Data
public class Position {
    
    private final UUID id;
    private final String assetId;
    private final double amount;
    private final double entryPrice;
    private final long openTime;
    private final PositionType type;
    
    public Position(String assetId, double amount, double entryPrice, PositionType type) {
        this.id = UUID.randomUUID();
        this.assetId = assetId;
        this.amount = amount;
        this.entryPrice = entryPrice;
        this.openTime = System.currentTimeMillis();
        this.type = type;
    }
    
    public double calculateProfit(double currentPrice) {
        if (type == PositionType.BUY) {
            return (currentPrice - entryPrice) * amount;
        } else {
            return (entryPrice - currentPrice) * amount;
        }
    }
    
    public double calculateValue(double currentPrice) {
        return amount * currentPrice;
    }
    
    public double calculateProfitPercentage(double currentPrice) {
        if (entryPrice == 0) return 0;
        return (calculateProfit(currentPrice) / (entryPrice * amount)) * 100;
    }
}