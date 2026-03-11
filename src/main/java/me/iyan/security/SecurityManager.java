package me.iyan.security;

import lombok.Getter;
import me.iyan.Broker;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class SecurityManager {
    
    private final Broker plugin;
    private final Map<UUID, Long> tradeCooldowns;
    private final Map<UUID, Long> guiCooldowns;
    private final Map<String, Long> transactionTimestamps;
    private final long TRADE_COOLDOWN_MS;
    private final long GUI_COOLDOWN_MS;
    private final long DUPLICATE_WINDOW_MS;
    
    public SecurityManager(Broker plugin) {
        this.plugin = plugin;
        this.tradeCooldowns = new HashMap<>();
        this.guiCooldowns = new HashMap<>();
        this.transactionTimestamps = new HashMap<>();
        this.TRADE_COOLDOWN_MS = plugin.getFileManager().getConfig("setting.yml").getLong("security.trade-cooldown-ms", 1000);
        this.GUI_COOLDOWN_MS = plugin.getFileManager().getConfig("setting.yml").getLong("security.gui-cooldown-ms", 500);
        this.DUPLICATE_WINDOW_MS = plugin.getFileManager().getConfig("setting.yml").getLong("security.duplicate-window-ms", 2000);
    }
    
    public boolean canTrade(UUID playerId) {
        Long lastTrade = tradeCooldowns.get(playerId);
        if (lastTrade == null) return true;
        return System.currentTimeMillis() - lastTrade >= TRADE_COOLDOWN_MS;
    }
    
    public void recordTrade(UUID playerId) {
        tradeCooldowns.put(playerId, System.currentTimeMillis());
    }
    
    public long getRemainingTradeCooldown(UUID playerId) {
        Long lastTrade = tradeCooldowns.get(playerId);
        if (lastTrade == null) return 0;
        long elapsed = System.currentTimeMillis() - lastTrade;
        return Math.max(0, TRADE_COOLDOWN_MS - elapsed);
    }
    
    public boolean canOpenGUI(UUID playerId) {
        Long lastGUI = guiCooldowns.get(playerId);
        if (lastGUI == null) return true;
        return System.currentTimeMillis() - lastGUI >= GUI_COOLDOWN_MS;
    }
    
    public void recordGUIOpen(UUID playerId) {
        guiCooldowns.put(playerId, System.currentTimeMillis());
    }
    
    public boolean isDuplicateTransaction(UUID playerId, String assetId, double amount, String type) {
        String key = playerId + "|" + assetId + "|" + amount + "|" + type;
        Long lastTimestamp = transactionTimestamps.get(key);
        
        if (lastTimestamp == null) {
            transactionTimestamps.put(key, System.currentTimeMillis());
            return false;
        }
        
        long elapsed = System.currentTimeMillis() - lastTimestamp;
        if (elapsed < DUPLICATE_WINDOW_MS) {
            return true;
        }
        
        transactionTimestamps.put(key, System.currentTimeMillis());
        return false;
    }
    
    public void clearOldTransactionRecords() {
        long now = System.currentTimeMillis();
        transactionTimestamps.entrySet().removeIf(entry -> 
            now - entry.getValue() > DUPLICATE_WINDOW_MS * 2
        );
    }
}