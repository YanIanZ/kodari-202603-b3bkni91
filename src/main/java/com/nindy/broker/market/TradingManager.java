package com.nindy.broker.market;

import com.nindy.broker.Broker;
import com.nindy.broker.data.PlayerData;
import com.nindy.broker.data.Position;
import com.nindy.broker.data.PositionType;
import com.nindy.broker.data.Transaction;
import com.nindy.broker.data.TransactionType;
import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class TradingManager {
    
    private final Broker plugin;
    private final Map<String, Asset> assets;
    
    public TradingManager(Broker plugin) {
        this.plugin = plugin;
        this.assets = new HashMap<>();
    }
    
    public void loadAssets() {
        assets.clear();
        FileConfiguration config = plugin.getFileManager().getConfig("assets.yml");
        if (config == null) {
            loadDefaultAssets();
            return;
        }
        
        if (config.getConfigurationSection("assets") == null) {
            loadDefaultAssets();
            return;
        }
        
        for (String key : config.getConfigurationSection("assets").getKeys(false)) {
            String path = "assets." + key;
            String displayName = config.getString(path + ".display-name", key);
            double basePrice = config.getDouble(path + ".base-price", 100.0);
            double minPrice = config.getDouble(path + ".min-price", 1.0);
            double maxPrice = config.getDouble(path + ".max-price", 10000.0);
            double volatility = config.getDouble(path + ".volatility", 0.02);
            
            assets.put(key.toLowerCase(), new Asset(key.toLowerCase(), displayName, basePrice, minPrice, maxPrice, volatility));
        }
        
        if (assets.isEmpty()) {
            loadDefaultAssets();
        }
    }
    
    private void loadDefaultAssets() {
        assets.put("zhin", new Asset("zhin", "Zhin", 500.0, 10.0, 5000.0, 0.03));
        assets.put("nanc", new Asset("nanc", "Nanc", 250.0, 5.0, 2500.0, 0.025));
        assets.put("fald", new Asset("fald", "Fald", 100.0, 1.0, 1000.0, 0.02));
    }
    
    public Asset getAsset(String id) {
        return assets.get(id.toLowerCase());
    }
    
    public Collection<Asset> getAllAssets() {
        return assets.values();
    }
    
    public TradeResult buyAsset(UUID playerUUID, String assetId, double amount) {
        if (!plugin.getMarketScheduler().isMarketOpen()) {
            return TradeResult.failure("Market is closed. Trading is only available Monday-Friday.");
        }
        
        Asset asset = getAsset(assetId);
        if (asset == null) {
            return TradeResult.failure("Asset not found: " + assetId);
        }
        
        PlayerData data = plugin.getDataManager().getPlayerData(playerUUID);
        if (data == null) {
            return TradeResult.failure("Player data not found.");
        }
        
        double totalCost = asset.getPrice() * amount;
        
        if (!plugin.getHookManager().hasEconomy()) {
            return TradeResult.failure("Economy not available.");
        }
        
        org.bukkit.OfflinePlayer offlinePlayer = plugin.getServer().getOfflinePlayer(playerUUID);
        if (!plugin.getHookManager().getEconomy().has(offlinePlayer, totalCost)) {
            return TradeResult.failure("Insufficient funds. Required: " + String.format("%.2f", totalCost));
        }
        
        plugin.getHookManager().getEconomy().withdrawPlayer(offlinePlayer, totalCost);
        
        Position position = new Position(assetId, amount, asset.getPrice(), PositionType.BUY);
        data.addPosition(position);
        data.addTransaction(new Transaction(assetId, TransactionType.BUY, amount, asset.getPrice()));
        
        asset.recordBuy(amount);
        
        plugin.getDataManager().savePlayerData(playerUUID);
        
        return TradeResult.success("Bought " + amount + " " + asset.getDisplayName() + " at " + String.format("%.2f", asset.getPrice()));
    }
    
    public TradeResult sellAsset(UUID playerUUID, String assetId, double amount) {
        if (!plugin.getMarketScheduler().isMarketOpen()) {
            return TradeResult.failure("Market is closed. Trading is only available Monday-Friday.");
        }
        
        Asset asset = getAsset(assetId);
        if (asset == null) {
            return TradeResult.failure("Asset not found: " + assetId);
        }
        
        PlayerData data = plugin.getDataManager().getPlayerData(playerUUID);
        if (data == null) {
            return TradeResult.failure("Player data not found.");
        }
        
        Position position = data.getPosition(assetId);
        if (position == null || position.getAmount() < amount) {
            return TradeResult.failure("Insufficient position. You don't hold enough " + asset.getDisplayName());
        }
        
        double profit = position.calculateProfit(asset.getPrice()) * (amount / position.getAmount());
        double saleValue = asset.getPrice() * amount;
        
        data.removePosition(position);
        
        if (amount < position.getAmount()) {
            Position remaining = new Position(assetId, position.getAmount() - amount, position.getEntryPrice(), PositionType.BUY);
            data.addPosition(remaining);
        }
        
        data.addTransaction(new Transaction(assetId, TransactionType.SELL, amount, asset.getPrice()));
        
        if (profit >= 0) {
            data.addProfit(profit);
        } else {
            data.addLoss(Math.abs(profit));
        }
        
        if (!plugin.getHookManager().hasEconomy()) {
            return TradeResult.failure("Economy not available.");
        }
        
        org.bukkit.OfflinePlayer offlinePlayer = plugin.getServer().getOfflinePlayer(playerUUID);
        plugin.getHookManager().getEconomy().depositPlayer(offlinePlayer, saleValue);
        
        asset.recordSell(amount);
        
        plugin.getDataManager().savePlayerData(playerUUID);
        
        String profitStr = profit >= 0 ? "+" + String.format("%.2f", profit) : String.format("%.2f", profit);
        return TradeResult.success("Sold " + amount + " " + asset.getDisplayName() + " at " + String.format("%.2f", asset.getPrice()) + " (P/L: " + profitStr + ")");
    }
}