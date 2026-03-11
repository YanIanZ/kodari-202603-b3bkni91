package me.iyan.nindyapi.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.iyan.Broker;
import me.iyan.data.PlayerData;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class PlaceholderHook extends PlaceholderExpansion {
    
    private final Broker plugin;
    
    public PlaceholderHook(Broker plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public @NotNull String getIdentifier() {
        return "broker";
    }
    
    @Override
    public @NotNull String getAuthor() {
        return "iYan";
    }
    
    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }
    
    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return null;
        
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        if (data == null) return null;
        
        switch (params.toLowerCase()) {
            case "balance":
                return String.format("%.2f", data.getBalance());
            case "profit":
                return String.format("%.2f", data.getTotalProfit());
            case "loss":
                return String.format("%.2f", data.getTotalLoss());
            case "netprofit":
                return String.format("%.2f", data.getTotalProfit() - data.getTotalLoss());
            case "trades":
                return String.valueOf(data.getTotalTrades());
            case "positions":
                return String.valueOf(data.getPositions().size());
            default:
                return null;
        }
    }
}