package me.iyan.security;

import lombok.Getter;
import me.iyan.Broker;
import me.iyan.data.PlayerData;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class AccountManager {
    
    private final Broker plugin;
    private final Map<UUID, AccountStatus> accountStatuses;
    private final File accountFile;
    
    public AccountManager(Broker plugin) {
        this.plugin = plugin;
        this.accountStatuses = new HashMap<>();
        this.accountFile = new File(plugin.getDataFolder(), "accounts.yml");
    }
    
    public void loadAccounts() {
        if (!accountFile.exists()) {
            return;
        }
        
        FileConfiguration config = YamlConfiguration.loadConfiguration(accountFile);
        for (String key : config.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                boolean banned = config.getBoolean(key + ".banned", false);
                boolean locked = config.getBoolean(key + ".locked", false);
                String banReason = config.getString(key + ".ban-reason");
                long banExpiry = config.getLong(key + ".ban-expiry", 0);
                
                accountStatuses.put(uuid, new AccountStatus(banned, locked, banReason, banExpiry));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }
    
    public void saveAccounts() {
        FileConfiguration config = new YamlConfiguration();
        
        for (Map.Entry<UUID, AccountStatus> entry : accountStatuses.entrySet()) {
            String key = entry.getKey().toString();
            AccountStatus status = entry.getValue();
            config.set(key + ".banned", status.isBanned());
            config.set(key + ".locked", status.isLocked());
            config.set(key + ".ban-reason", status.getBanReason());
            config.set(key + ".ban-expiry", status.getBanExpiry());
        }
        
        try {
            config.save(accountFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save accounts");
            e.printStackTrace();
        }
    }
    
    public void banAccount(UUID playerId, String reason, long durationMs) {
        AccountStatus status = accountStatuses.computeIfAbsent(playerId, k -> new AccountStatus());
        status.setBanned(true);
        status.setBanReason(reason);
        status.setBanExpiry(durationMs > 0 ? System.currentTimeMillis() + durationMs : 0);
        
        PlayerData data = plugin.getDataManager().getPlayerData(playerId);
        if (data != null) {
            data.setBanned(true);
            data.setBanReason(reason);
            data.setBanExpiry(status.getBanExpiry());
        }
        
        saveAccounts();
    }
    
    public void unbanAccount(UUID playerId) {
        AccountStatus status = accountStatuses.get(playerId);
        if (status != null) {
            status.setBanned(false);
            status.setBanReason(null);
            status.setBanExpiry(0);
        }
        
        PlayerData data = plugin.getDataManager().getPlayerData(playerId);
        if (data != null) {
            data.setBanned(false);
            data.setBanReason(null);
            data.setBanExpiry(0);
        }
        
        saveAccounts();
    }
    
    public void lockAccount(UUID playerId) {
        AccountStatus status = accountStatuses.computeIfAbsent(playerId, k -> new AccountStatus());
        status.setLocked(true);
        
        PlayerData data = plugin.getDataManager().getPlayerData(playerId);
        if (data != null) {
            data.setLocked(true);
        }
        
        saveAccounts();
    }
    
    public void unlockAccount(UUID playerId) {
        AccountStatus status = accountStatuses.get(playerId);
        if (status != null) {
            status.setLocked(false);
        }
        
        PlayerData data = plugin.getDataManager().getPlayerData(playerId);
        if (data != null) {
            data.setLocked(false);
        }
        
        saveAccounts();
    }
    
    public boolean isBanned(UUID playerId) {
        AccountStatus status = accountStatuses.get(playerId);
        if (status == null) return false;
        
        if (!status.isBanned()) return false;
        if (status.getBanExpiry() == 0) return true;
        if (System.currentTimeMillis() < status.getBanExpiry()) return true;
        
        unbanAccount(playerId);
        return false;
    }
    
    public boolean isLocked(UUID playerId) {
        AccountStatus status = accountStatuses.get(playerId);
        return status != null && status.isLocked();
    }
    
    @Getter
    public static class AccountStatus {
        private boolean banned;
        private boolean locked;
        private String banReason;
        private long banExpiry;
        
        public AccountStatus() {
            this.banned = false;
            this.locked = false;
        }
        
        public AccountStatus(boolean banned, boolean locked, String banReason, long banExpiry) {
            this.banned = banned;
            this.locked = locked;
            this.banReason = banReason;
            this.banExpiry = banExpiry;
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
    }
}