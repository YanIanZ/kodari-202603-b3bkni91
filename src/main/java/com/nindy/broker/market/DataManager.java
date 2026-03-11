package com.nindy.broker.market;

import com.nindy.broker.Broker;
import com.nindy.broker.data.PlayerData;
import com.nindy.broker.data.Position;
import com.nindy.broker.data.PositionType;
import com.nindy.broker.data.Transaction;
import com.nindy.broker.data.TransactionType;
import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class DataManager {
    
    private final Broker plugin;
    private final Map<UUID, PlayerData> playerDataMap;
    private File dataFolder;
    
    public DataManager(Broker plugin) {
        this.plugin = plugin;
        this.playerDataMap = new HashMap<>();
        this.dataFolder = new File(plugin.getDataFolder(), "playerdata");
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }
    
    public void loadAllData() {
        playerDataMap.clear();
        File[] files = dataFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;
        
        for (File file : files) {
            String name = file.getName().replace(".yml", "");
            try {
                UUID uuid = UUID.fromString(name);
                PlayerData data = loadPlayerData(uuid, file);
                playerDataMap.put(uuid, data);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }
    
    private PlayerData loadPlayerData(UUID uuid, File file) {
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        PlayerData data = new PlayerData(uuid);
        
        data.setBalance(config.getDouble("balance", 0.0));
        data.setTotalProfit(config.getDouble("total-profit", 0.0));
        data.setTotalLoss(config.getDouble("total-loss", 0.0));
        data.setTotalTrades(config.getInt("total-trades", 0));
        
        if (config.isConfigurationSection("positions")) {
            for (String key : config.getConfigurationSection("positions").getKeys(false)) {
                String path = "positions." + key;
                String assetId = config.getString(path + ".asset-id", "");
                double amount = config.getDouble(path + ".amount", 0);
                double entryPrice = config.getDouble(path + ".entry-price", 0);
                String typeStr = config.getString(path + ".type", "BUY");
                PositionType type = PositionType.valueOf(typeStr);
                data.addPosition(new Position(assetId, amount, entryPrice, type));
            }
        }
        
        return data;
    }
    
    public void saveAllData() {
        for (Map.Entry<UUID, PlayerData> entry : playerDataMap.entrySet()) {
            savePlayerData(entry.getKey());
        }
    }
    
    public void savePlayerData(UUID uuid) {
        PlayerData data = playerDataMap.get(uuid);
        if (data == null) return;
        
        File file = new File(dataFolder, uuid.toString() + ".yml");
        FileConfiguration config = new YamlConfiguration();
        
        config.set("balance", data.getBalance());
        config.set("total-profit", data.getTotalProfit());
        config.set("total-loss", data.getTotalLoss());
        config.set("total-trades", data.getTotalTrades());
        
        int i = 0;
        for (Position pos : data.getPositions()) {
            String path = "positions." + i;
            config.set(path + ".asset-id", pos.getAssetId());
            config.set(path + ".amount", pos.getAmount());
            config.set(path + ".entry-price", pos.getEntryPrice());
            config.set(path + ".type", pos.getType().name());
            i++;
        }
        
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save player data for " + uuid);
        }
    }
    
    public PlayerData getPlayerData(UUID uuid) {
        return playerDataMap.computeIfAbsent(uuid, PlayerData::new);
    }
    
    public boolean hasPlayerData(UUID uuid) {
        return playerDataMap.containsKey(uuid);
    }
    
    public void loadPlayerData(UUID uuid) {
        File file = new File(dataFolder, uuid.toString() + ".yml");
        if (file.exists()) {
            PlayerData data = loadPlayerData(uuid, file);
            playerDataMap.put(uuid, data);
        } else {
            playerDataMap.put(uuid, new PlayerData(uuid));
        }
    }
    
    public void unloadPlayerData(UUID uuid) {
        playerDataMap.remove(uuid);
    }
}