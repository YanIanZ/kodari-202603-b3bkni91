package me.iyan.addon;

import lombok.Getter;
import me.iyan.Broker;
import me.iyan.data.PositionType;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class AddonManager {

    private final Broker plugin;
    private final Map<String, BrokerAddon> addons;

    public AddonManager(Broker plugin) {
        this.plugin = plugin;
        this.addons = new LinkedHashMap<>();
    }

    public boolean register(BrokerAddon addon) {
        if (addons.containsKey(addon.getId())) {
            plugin.getLogger().warning("[AddonManager] Addon '" + addon.getId() + "' is already registered.");
            return false;
        }
        try {
            addon.onEnable(plugin);
            addons.put(addon.getId(), addon);
            plugin.getLogger().info("[AddonManager] Loaded addon: " + addon.getName() + " v" + addon.getVersion());
            return true;
        } catch (Exception e) {
            plugin.getLogger().severe("[AddonManager] Failed to enable addon '" + addon.getName() + "': " + e.getMessage());
            return false;
        }
    }

    public boolean unregister(String id) {
        BrokerAddon addon = addons.remove(id);
        if (addon == null) return false;
        try {
            addon.onDisable();
        } catch (Exception e) {
            plugin.getLogger().warning("[AddonManager] Error while disabling addon '" + id + "': " + e.getMessage());
        }
        return true;
    }

    public void unregisterAll() {
        for (Map.Entry<String, BrokerAddon> entry : addons.entrySet()) {
            try {
                entry.getValue().onDisable();
            } catch (Exception e) {
                plugin.getLogger().warning("[AddonManager] Error disabling addon '" + entry.getKey() + "': " + e.getMessage());
            }
        }
        addons.clear();
    }

    public BrokerAddon getAddon(String id) {
        return addons.get(id);
    }

    public Collection<BrokerAddon> getAllAddons() {
        return addons.values();
    }

    public boolean isRegistered(String id) {
        return addons.containsKey(id);
    }

    public void fireTradeOpened(UUID playerId, String assetId, double investmentAmount, PositionType type, double price) {
        for (BrokerAddon addon : addons.values()) {
            try {
                addon.onTradeOpened(playerId, assetId, investmentAmount, type, price);
            } catch (Exception e) {
                plugin.getLogger().warning("[AddonManager] Addon '" + addon.getId() + "' threw error on tradeOpened: " + e.getMessage());
            }
        }
    }

    public void fireTradeClosed(UUID playerId, String assetId, double profit, double exitPrice) {
        for (BrokerAddon addon : addons.values()) {
            try {
                addon.onTradeClosed(playerId, assetId, profit, exitPrice);
            } catch (Exception e) {
                plugin.getLogger().warning("[AddonManager] Addon '" + addon.getId() + "' threw error on tradeClosed: " + e.getMessage());
            }
        }
    }

    public void firePriceUpdate(Map<String, Double> prices) {
        for (BrokerAddon addon : addons.values()) {
            try {
                addon.onPriceUpdate(prices);
            } catch (Exception e) {
                plugin.getLogger().warning("[AddonManager] Addon '" + addon.getId() + "' threw error on priceUpdate: " + e.getMessage());
            }
        }
    }
}