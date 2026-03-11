package com.nindy.broker.api.hook;

import com.nindy.broker.Broker;
import com.nindy.broker.data.PlayerData;
import com.nindy.broker.data.Position;
import com.nindy.broker.market.Asset;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class PlaceholderHook extends PlaceholderExpansion {
    
    private final Broker plugin;
    
    public PlaceholderHook(Broker plugin) {
        this.plugin = plugin;
    }
    
    @Override
    @NotNull
    public String getIdentifier() {
        return "broker";
    }
    
    @Override
    @NotNull
    public String getAuthor() {
        return "Nindy";
    }
    
    @Override
    @NotNull
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }
    
    @Override
    public boolean persist() {
        return true;
    }
    
    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return null;
        
        PlayerData data = plugin.getDataManager() != null ? plugin.getDataManager().getPlayerData(player.getUniqueId()) : null;
        if (data == null) return null;
        
        switch (params.toLowerCase()) {
            case "balance":
                return String.format("%.2f", data.getBalance());
            case "profit":
                return String.format("%.2f", data.getTotalProfit());
            case "loss":
                return String.format("%.2f", data.getTotalLoss());
            case "trades":
                return String.valueOf(data.getTotalTrades());
            case "positions":
                return String.valueOf(data.getPositions().size());
            case "portfolio_value":
                double value = data.getPositions().stream()
                    .mapToDouble(pos -> {
                        Asset asset = plugin.getMarketManager().getAsset(pos.getAssetId());
                        return asset != null ? pos.getAmount() * asset.getPrice() : 0;
                    })
                    .sum();
                return String.format("%.2f", value);
            default:
                if (params.startsWith("asset_")) {
                    String assetId = params.substring(6);
                    Asset asset = plugin.getMarketManager().getAsset(assetId);
                    if (asset != null) {
                        return String.format("%.2f", asset.getPrice());
                    }
                }
                return null;
        }
    }
}