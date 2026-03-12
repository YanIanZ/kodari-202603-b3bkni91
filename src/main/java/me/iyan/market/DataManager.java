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
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class DataManager {

    private final Broker plugin;
    private final Map<UUID, PlayerData> playerDataMap;
    private final File dataFolder;

    public DataManager(Broker plugin) {
        this.plugin = plugin;
        this.playerDataMap = new ConcurrentHashMap<>();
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
            try {
                String uuidStr = file.getName().replace(".yml", "");
                UUID uuid = UUID.fromString(uuidStr);
                PlayerData data = loadPlayerData(uuid, file);
                if (data != null) {
                    playerDataMap.put(uuid, data);
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private PlayerData loadPlayerData(UUID uuid, File file) {
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        PlayerData data = new PlayerData(uuid);
        data.setBalance(config.getDouble("balance", 0));
        data.setTotalProfit(config.getDouble("total-profit", 0));
        data.setTotalLoss(config.getDouble("total-loss", 0));
        data.setTotalTrades(config.getInt("total-trades", 0));
        data.setBanned(config.getBoolean("banned", false));
        data.setLocked(config.getBoolean("locked", false));
        data.setBanReason(config.getString("ban-reason"));
        data.setBanExpiry(config.getLong("ban-expiry", 0));

        ConfigurationSection posSection = config.getConfigurationSection("positions");
        if (posSection != null) {
            for (String key : posSection.getKeys(false)) {
                ConfigurationSection ps = posSection.getConfigurationSection(key);
                if (ps != null) {
                    String assetId = ps.getString("asset-id");
                    double amount = ps.getDouble("amount");
                    double entryPrice = ps.getDouble("entry-price");
                    String typeStr = ps.getString("type", "BUY");
                    PositionType type = PositionType.valueOf(typeStr);
                    Position position = new Position(assetId, amount, entryPrice, type);
                    data.addPosition(position);
                }
            }
        }

        ConfigurationSection txSection = config.getConfigurationSection("transactions");
        if (txSection != null) {
            for (String key : txSection.getKeys(false)) {
                ConfigurationSection ts = txSection.getConfigurationSection(key);
                if (ts != null) {
                    String assetId = ts.getString("asset-id", "unknown");
                    String typeStr = ts.getString("type", "BUY");
                    TransactionType type = TransactionType.valueOf(typeStr);
                    double amount = ts.getDouble("amount");
                    double price = ts.getDouble("price");
                    double profitLoss = ts.getDouble("profit-loss");
                    Transaction tx = new Transaction(uuid, assetId, type, amount, price, profitLoss);
                    data.getTransactionHistory().add(tx);
                }
            }
        }

        return data;
    }

    public void saveAllData() {
        for (Map.Entry<UUID, PlayerData> entry : playerDataMap.entrySet()) {
            savePlayerData(entry.getKey(), entry.getValue());
        }
    }

    public void savePlayerData(UUID uuid, PlayerData data) {
        File file = new File(dataFolder, uuid.toString() + ".yml");
        FileConfiguration config = new YamlConfiguration();

        config.set("balance", data.getBalance());
        config.set("total-profit", data.getTotalProfit());
        config.set("total-loss", data.getTotalLoss());
        config.set("total-trades", data.getTotalTrades());
        config.set("banned", data.isBanned());
        config.set("locked", data.isLocked());
        config.set("ban-reason", data.getBanReason());
        config.set("ban-expiry", data.getBanExpiry());

        int posIdx = 0;
        for (Position pos : data.getPositions()) {
            String path = "positions." + posIdx;
            config.set(path + ".asset-id", pos.getAssetId());
            config.set(path + ".amount", pos.getAmount());
            config.set(path + ".entry-price", pos.getEntryPrice());
            config.set(path + ".type", pos.getType().name());
            posIdx++;
        }

        int txIdx = 0;
        for (Transaction tx : data.getTransactionHistory()) {
            String path = "transactions." + txIdx;
            config.set(path + ".asset-id", tx.getAssetId());
            config.set(path + ".type", tx.getType().name());
            config.set(path + ".amount", tx.getAmount());
            config.set(path + ".price", tx.getPrice());
            config.set(path + ".profit-loss", tx.getProfitLoss());
            config.set(path + ".timestamp", tx.getTimestamp());
            txIdx++;
        }

        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save player data: " + uuid);
        }
    }

    public PlayerData getPlayerData(UUID uuid) {
        return playerDataMap.computeIfAbsent(uuid, k -> {
            double startingBalance = 0;
            FileConfiguration cfg = plugin.getFileManager().getConfig("setting.yml");
            if (cfg != null) {
                startingBalance = cfg.getDouble("economy.starting-balance", 10000.0);
            }
            PlayerData data = new PlayerData(uuid);
            data.setBalance(startingBalance);
            return data;
        });
    }

    public Map<UUID, PlayerData> getAllPlayerData() {
        return playerDataMap;
    }
}