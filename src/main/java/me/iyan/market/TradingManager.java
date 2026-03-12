package me.iyan.market;

import lombok.Getter;
import me.iyan.Broker;
import me.iyan.data.PlayerData;
import me.iyan.data.Position;
import me.iyan.data.PositionType;
import me.iyan.data.Transaction;
import me.iyan.data.TransactionType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
public class TradingManager {

    private final Broker plugin;
    private final Map<String, Asset> assets;

    public TradingManager(Broker plugin) {
        this.plugin = plugin;
        this.assets = new LinkedHashMap<>();
    }

    public void loadAssets() {
        assets.clear();
        FileConfiguration config = plugin.getFileManager().getConfig("assets.yml");
        if (config == null) return;

        ConfigurationSection section = config.getConfigurationSection("assets");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            ConfigurationSection assetSection = section.getConfigurationSection(key);
            if (assetSection == null) continue;

            String displayName = assetSection.getString("display-name", key);
            String symbol = assetSection.getString("symbol", key.toUpperCase());
            double basePrice = assetSection.getDouble("base-price", 100.0);
            String icon = assetSection.getString("icon", "PAPER");
            List<String> description = assetSection.getStringList("description");

            Asset asset = new Asset(key, displayName, symbol, basePrice, icon, description);
            assets.put(key, asset);
        }
    }

    public Asset getAsset(String id) {
        return assets.get(id);
    }

    public Collection<Asset> getAllAssets() {
        return assets.values();
    }

    public boolean isMarketOpen() {
        FileConfiguration config = plugin.getFileManager().getConfig("setting.yml");
        boolean weekendClosed = config != null && config.getBoolean("market.weekend-closed", true);
        if (!weekendClosed) return true;

        DayOfWeek day = LocalDate.now().getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
    }

    public TradeResult openPosition(UUID playerId, String assetId, double investmentAmount, PositionType type) {
        if (!isMarketOpen()) {
            return TradeResult.fail("Market is closed!");
        }

        Asset asset = getAsset(assetId);
        if (asset == null) {
            return TradeResult.fail("Asset not found!");
        }

        PlayerData data = plugin.getDataManager().getPlayerData(playerId);
        if (data.isBannedNow()) {
            return TradeResult.fail("Your account is banned!");
        }
        if (data.isLocked()) {
            return TradeResult.fail("Your account is locked!");
        }

        if (!plugin.getSecurityManager().canTrade(playerId)) {
            long remaining = plugin.getSecurityManager().getRemainingTradeCooldown(playerId);
            return TradeResult.fail("Trade cooldown! Wait " + remaining + "ms");
        }

        if (plugin.getSecurityManager().isDuplicateTransaction(playerId, assetId, investmentAmount, type.name())) {
            return TradeResult.fail("Duplicate transaction detected!");
        }

        FileConfiguration config = plugin.getFileManager().getConfig("setting.yml");
        double minInvestment = config != null ? config.getDouble("trading.min-investment", 10.0) : 10.0;
        double maxInvestment = config != null ? config.getDouble("trading.max-investment", 100000.0) : 100000.0;

        if (investmentAmount < minInvestment || investmentAmount > maxInvestment) {
            return TradeResult.fail("Amount must be between $" + minInvestment + " and $" + maxInvestment);
        }

        if (data.getBalance() < investmentAmount) {
            return TradeResult.fail("Insufficient funds!");
        }

        double spread = config != null ? config.getDouble("trading.spread-percentage", 0.1) : 0.1;
        double effectivePrice = type == PositionType.BUY
            ? asset.getPrice() * (1 + spread / 100)
            : asset.getPrice() * (1 - spread / 100);

        double units = investmentAmount / effectivePrice;

        data.setBalance(data.getBalance() - investmentAmount);
        Position position = new Position(assetId, units, effectivePrice, type);
        data.addPosition(position);

        Transaction tx = new Transaction(playerId, assetId, type == PositionType.BUY ? TransactionType.BUY : TransactionType.SELL, investmentAmount, effectivePrice, 0);
        data.addTransaction(tx);

        if (type == PositionType.BUY) {
            asset.setBuyVolume(asset.getBuyVolume() + investmentAmount);
        } else {
            asset.setSellVolume(asset.getSellVolume() + investmentAmount);
        }

        plugin.getSecurityManager().recordTrade(playerId);

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () ->
            plugin.getTransactionLogger().logTransaction(tx)
        );

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () ->
            plugin.getDataManager().savePlayerData(playerId, data)
        );

        plugin.getNindyAPI().getAddonManager().fireTradeOpened(playerId, assetId, investmentAmount, type, effectivePrice);

        return TradeResult.success("Position opened!", 0);
    }

    public TradeResult closePosition(UUID playerId, Position position) {
        if (position == null) {
            return TradeResult.fail("Position not found!");
        }

        Asset asset = getAsset(position.getAssetId());
        if (asset == null) {
            return TradeResult.fail("Asset not found!");
        }

        PlayerData data = plugin.getDataManager().getPlayerData(playerId);
        if (data.isLocked()) {
            return TradeResult.fail("Your account is locked!");
        }

        if (!plugin.getSecurityManager().canTrade(playerId)) {
            long remaining = plugin.getSecurityManager().getRemainingTradeCooldown(playerId);
            return TradeResult.fail("Trade cooldown! Wait " + remaining + "ms");
        }

        double profit = position.calculateProfit(asset.getPrice());
        double returnAmount = (position.getAmount() * position.getEntryPrice()) + profit;

        data.setBalance(data.getBalance() + returnAmount);
        data.removePosition(position);

        if (profit >= 0) {
            data.addProfit(profit);
        } else {
            data.addLoss(Math.abs(profit));
        }

        TransactionType txType = position.getType() == PositionType.BUY ? TransactionType.SELL : TransactionType.BUY;
        Transaction tx = new Transaction(playerId, position.getAssetId(), txType, position.getAmount(), asset.getPrice(), profit);
        data.addTransaction(tx);

        plugin.getSecurityManager().recordTrade(playerId);

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () ->
            plugin.getTransactionLogger().logTransaction(tx)
        );

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () ->
            plugin.getDataManager().savePlayerData(playerId, data)
        );

        plugin.getNindyAPI().getAddonManager().fireTradeClosed(playerId, position.getAssetId(), profit, asset.getPrice());

        return TradeResult.success("Position closed!", profit);
    }

    public double calculatePortfolioValue(UUID playerId) {
        PlayerData data = plugin.getDataManager().getPlayerData(playerId);
        double value = 0;
        for (Position pos : data.getPositions()) {
            Asset asset = getAsset(pos.getAssetId());
            if (asset != null) {
                value += pos.calculateValue(asset.getPrice());
            }
        }
        return value;
    }

    public double calculateUnrealizedPnL(UUID playerId) {
        PlayerData data = plugin.getDataManager().getPlayerData(playerId);
        double pnl = 0;
        for (Position pos : data.getPositions()) {
            Asset asset = getAsset(pos.getAssetId());
            if (asset != null) {
                pnl += pos.calculateProfit(asset.getPrice());
            }
        }
        return pnl;
    }
}