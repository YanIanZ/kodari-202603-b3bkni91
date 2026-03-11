package me.iyan.data;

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
    private boolean banned;
    private boolean locked;
    private String banReason;
    private long banExpiry;
    
    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.balance = 0.0;
        this.totalProfit = 0.0;
        this.totalLoss = 0.0;
        this.totalTrades = 0;
        this.positions = new ArrayList<>();
        this.transactionHistory = new ArrayList<>();
        this.banned = false;
        this.locked = false;
        this.banReason = null;
        this.banExpiry = 0;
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
        transactionHistory.add(0, transaction);
        if (transactionHistory.size() > 100) {
            transactionHistory.remove(100);
        }
        totalTrades++;
    }
    
    public void addProfit(double amount) {
        totalProfit += amount;
        balance += amount;
    }
    
    public void addLoss(double amount) {
        totalLoss += amount;
        balance -= amount;
    }
    
    public double getNetProfit() {
        return totalProfit - totalLoss;
    }
    
    public double calculateTotalPnL(me.iyan.market.TradingManager tradingManager) {
        double unrealizedPnL = 0.0;
        for (Position position : positions) {
            me.iyan.market.Asset asset = tradingManager.getAsset(position.getAssetId());
            if (asset != null) {
                unrealizedPnL += position.calculateProfit(asset.getPrice());
            }
        }
        return getNetProfit() + unrealizedPnL;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void setBanned(boolean banned) {
        this.banned = banned;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public void setBanReason(String banReason) {
        this.banReason = banReason;
    }

    public void setBanExpiry(long banExpiry) {
        this.banExpiry = banExpiry;
    }

    public void setTotalProfit(double totalProfit) {
        this.totalProfit = totalProfit;
    }

    public void setTotalLoss(double totalLoss) {
        this.totalLoss = totalLoss;
    }

    public void setTotalTrades(int totalTrades) {
        this.totalTrades = totalTrades;
    }
    
    public boolean isBannedNow() {
        if (!banned) return false;
        if (banExpiry == 0) return true;
        if (System.currentTimeMillis() < banExpiry) return true;
        banned = false;
        banReason = null;
        banExpiry = 0;
        return false;
    }
    
    public void resetStats() {
        balance = 0.0;
        totalProfit = 0.0;
        totalLoss = 0.0;
        totalTrades = 0;
        positions.clear();
        transactionHistory.clear();
    }
}