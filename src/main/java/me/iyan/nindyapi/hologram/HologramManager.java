package me.iyan.nindyapi.hologram;

import lombok.Getter;
import me.iyan.Broker;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
public class HologramManager {

    private final Broker plugin;
    private final HologramInternalManager internalManager;
    private final Map<String, HologramData> registeredHolograms;
    private final boolean fancyHologramsEnabled;

    public HologramManager(Broker plugin) {
        this.plugin = plugin;
        this.registeredHolograms = new HashMap<>();
        this.fancyHologramsEnabled = Bukkit.getPluginManager().getPlugin("FancyHolograms") != null;

        if (fancyHologramsEnabled) {
            this.internalManager = new HologramInternalManager(plugin);
            plugin.getLogger().info("FancyHolograms integration active.");
        } else {
            this.internalManager = null;
            plugin.getLogger().info("FancyHolograms not found — hologram features are disabled.");
        }

        loadFromConfig();
    }

    public void spawnAll() {
        if (!fancyHologramsEnabled) return;
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            for (HologramData data : registeredHolograms.values()) {
                List<String> lines = buildLines(data);
                internalManager.createOrUpdate(data.getName(), data.getLocation(), lines);
                if (data.isInteractive() && data.getInteractionUUID() == null) {
                    String uid = spawnInteractionEntity(data);
                    data.setInteractionUUID(uid);
                }
            }
            if (!registeredHolograms.isEmpty()) {
                saveToConfig();
            }
        });
    }

    public boolean createHologram(String name, HologramType type, String assetId, Location location, boolean interactive) {
        if (!fancyHologramsEnabled) return false;

        HologramData existing = registeredHolograms.get(name);
        if (existing != null) {
            removeInteractionEntity(existing);
            internalManager.remove(name);
        }

        List<String> lines = buildLines(new HologramData(name, type, assetId, location, interactive, null));
        internalManager.createOrUpdate(name, location, lines);

        HologramData data = new HologramData(name, type, assetId, location, interactive, null);
        registeredHolograms.put(name, data);

        if (interactive) {
            String uid = spawnInteractionEntity(data);
            data.setInteractionUUID(uid);
        }

        saveToConfig();
        return true;
    }

    public boolean removeHologram(String name) {
        HologramData data = registeredHolograms.remove(name);
        if (data == null) return false;

        if (fancyHologramsEnabled) {
            internalManager.remove(name);
        }
        removeInteractionEntity(data);
        saveToConfig();
        return true;
    }

    public void removeAll() {
        if (fancyHologramsEnabled && internalManager != null) {
            internalManager.removeAll();
        }
        for (HologramData data : registeredHolograms.values()) {
            removeInteractionEntity(data);
        }
        registeredHolograms.clear();
    }

    public void updateAll() {
        if (!fancyHologramsEnabled || internalManager == null) return;
        for (HologramData data : registeredHolograms.values()) {
            List<String> lines = buildLines(data);
            internalManager.createOrUpdate(data.getName(), null, lines);
        }
    }

    public HologramData getByInteractionUUID(String uuid) {
        return registeredHolograms.values().stream()
            .filter(d -> uuid.equals(d.getInteractionUUID()))
            .findFirst()
            .orElse(null);
    }

    public List<String> getHologramNames() {
        return new ArrayList<>(registeredHolograms.keySet());
    }

    public boolean isEnabled() {
        return fancyHologramsEnabled;
    }

    private List<String> buildLines(HologramData data) {
        List<String> lines = new ArrayList<>();

        switch (data.getType()) {
            case LEADERBOARD_TRADERS -> {
                lines.add(plugin.getMessageManager().colorize("&#FFD700&l⭐ Top Traders ⭐"));
                lines.add(plugin.getMessageManager().colorize("&#444444&m──────────────────────"));
                List<me.iyan.leaderboard.LeaderboardManager.LeaderboardEntry> traders =
                    plugin.getLeaderboardManager().getTopTraders();
                if (traders.isEmpty()) {
                    lines.add(plugin.getMessageManager().colorize("&#888888 No traders yet..."));
                } else {
                    for (int i = 0; i < Math.min(traders.size(), 5); i++) {
                        me.iyan.leaderboard.LeaderboardManager.LeaderboardEntry e = traders.get(i);
                        String rankColor = i == 0 ? "&#FFD700" : i == 1 ? "&#C0C0C0" : i == 2 ? "&#CD7F32" : "&#AAAAAA";
                        lines.add(plugin.getMessageManager().colorize(rankColor + "#" + (i + 1) + " &#FFFFFF" + e.getName() + " &#666666- &#3FB950" + e.getTrades() + " trades"));
                    }
                }
            }
            case LEADERBOARD_PROFIT -> {
                lines.add(plugin.getMessageManager().colorize("&#FFA500&l💰 Most Profit 💰"));
                lines.add(plugin.getMessageManager().colorize("&#444444&m──────────────────────"));
                List<me.iyan.leaderboard.LeaderboardManager.LeaderboardEntry> profits =
                    plugin.getLeaderboardManager().getTopProfit();
                if (profits.isEmpty()) {
                    lines.add(plugin.getMessageManager().colorize("&#888888 No traders yet..."));
                } else {
                    for (int i = 0; i < Math.min(profits.size(), 5); i++) {
                        me.iyan.leaderboard.LeaderboardManager.LeaderboardEntry e = profits.get(i);
                        String rankColor = i == 0 ? "&#FFD700" : i == 1 ? "&#C0C0C0" : i == 2 ? "&#CD7F32" : "&#AAAAAA";
                        String pStr = e.getProfit() >= 0 ? "&#3FB950+$" : "&#F85149-$";
                        lines.add(plugin.getMessageManager().colorize(rankColor + "#" + (i + 1) + " &#FFFFFF" + e.getName() + " &#666666- " + pStr + String.format("%.2f", Math.abs(e.getProfit()))));
                    }
                }
            }
            case ASSET_PRICE -> {
                me.iyan.market.Asset asset = data.getAssetId() != null ? plugin.getTradingManager().getAsset(data.getAssetId()) : null;
                if (asset != null) {
                    String changeColor = asset.isPriceUp() ? "&#3FB950" : "&#F85149";
                    String arrow = asset.isPriceUp() ? "▲" : "▼";
                    lines.add(plugin.getMessageManager().colorize(asset.getDisplayName()));
                    lines.add(plugin.getMessageManager().colorize("&#888888" + asset.getSymbol()));
                    lines.add(plugin.getMessageManager().colorize("&#58A6FF$" + String.format("%.4f", asset.getPrice())));
                    lines.add(plugin.getMessageManager().colorize(changeColor + arrow + " " + String.format("%.2f", Math.abs(asset.getPriceChange())) + "%"));
                    lines.add(plugin.getMessageManager().colorize("&#3FB950↑ " + String.format("%.0f", asset.getBuyVolume()) + "  &#F85149↓ " + String.format("%.0f", asset.getSellVolume())));
                    if (data.isInteractive()) {
                        lines.add(plugin.getMessageManager().colorize("&#FFD700✦ Right-click to trade ✦"));
                    }
                } else {
                    lines.add(plugin.getMessageManager().colorize("&#F85149Unknown Asset: " + data.getAssetId()));
                }
            }
            case MARKET_OVERVIEW -> {
                boolean open = plugin.getTradingManager().isMarketOpen();
                lines.add(plugin.getMessageManager().colorize("&#58A6FF&l📊 Market Overview 📊"));
                lines.add(plugin.getMessageManager().colorize("&#444444&m──────────────────────"));
                String statusColor = open ? "&#3FB950" : "&#F85149";
                lines.add(plugin.getMessageManager().colorize("Status: " + statusColor + (open ? "● OPEN" : "● CLOSED")));
                lines.add(" ");
                for (me.iyan.market.Asset a : plugin.getTradingManager().getAllAssets()) {
                    String c = a.isPriceUp() ? "&#3FB950▲" : "&#F85149▼";
                    lines.add(plugin.getMessageManager().colorize("&#CCCCCC" + a.getSymbol() + " &#888888" + c + " &#FFFFFF$" + String.format("%.4f", a.getPrice())));
                }
                if (data.isInteractive()) {
                    lines.add(plugin.getMessageManager().colorize("&#FFD700✦ Right-click to browse ✦"));
                }
            }
            default -> {
                lines.add(plugin.getMessageManager().colorize("&#FFD700" + data.getName()));
            }
        }
        return lines;
    }

    private String spawnInteractionEntity(HologramData data) {
        if (data.getLocation() == null || data.getLocation().getWorld() == null) return null;
        try {
            Location loc = data.getLocation().clone();
            org.bukkit.entity.Interaction entity =
                (org.bukkit.entity.Interaction) loc.getWorld().spawnEntity(loc, EntityType.INTERACTION);
            entity.setInteractionWidth(1.2f);
            entity.setInteractionHeight(2.5f);
            entity.setResponsive(true);
            entity.setPersistent(false);
            return entity.getUniqueId().toString();
        } catch (Exception e) {
            plugin.getLogger().warning("Could not spawn interaction entity for hologram '" + data.getName() + "': " + e.getMessage());
            return null;
        }
    }

    private void removeInteractionEntity(HologramData data) {
        if (data.getInteractionUUID() == null) return;
        try {
            UUID uuid = UUID.fromString(data.getInteractionUUID());
            Entity entity = Bukkit.getEntity(uuid);
            if (entity != null) entity.remove();
        } catch (Exception ignored) {}
    }

    private void loadFromConfig() {
        FileConfiguration cfg = plugin.getFileManager().getConfig("holograms.yml");
        if (cfg == null) return;

        ConfigurationSection section = cfg.getConfigurationSection("holograms");
        if (section == null) return;

        for (String name : section.getKeys(false)) {
            ConfigurationSection hs = section.getConfigurationSection(name);
            if (hs == null) continue;

            HologramType type = HologramType.fromString(hs.getString("type", "CUSTOM"));
            String assetId = hs.getString("asset-id");
            boolean interactive = hs.getBoolean("interactive", false);
            String interactionUUID = hs.getString("interaction-uuid");
            Location loc = parseLocation(hs, "location");

            if (loc == null) continue;

            HologramData data = new HologramData(name, type, assetId, loc, interactive, interactionUUID);
            registeredHolograms.put(name, data);
        }

        if (!registeredHolograms.isEmpty()) {
            plugin.getLogger().info("Loaded " + registeredHolograms.size() + " hologram definition(s).");
        }
    }

    public void saveToConfig() {
        FileConfiguration cfg = plugin.getFileManager().getConfig("holograms.yml");
        if (cfg == null) return;

        cfg.set("holograms", null);

        for (HologramData data : registeredHolograms.values()) {
            String path = "holograms." + data.getName();
            cfg.set(path + ".type", data.getType().name());
            if (data.getAssetId() != null) cfg.set(path + ".asset-id", data.getAssetId());
            cfg.set(path + ".interactive", data.isInteractive());
            if (data.getInteractionUUID() != null) cfg.set(path + ".interaction-uuid", data.getInteractionUUID());

            Location loc = data.getLocation();
            if (loc != null && loc.getWorld() != null) {
                cfg.set(path + ".location.world", loc.getWorld().getName());
                cfg.set(path + ".location.x", loc.getX());
                cfg.set(path + ".location.y", loc.getY());
                cfg.set(path + ".location.z", loc.getZ());
            }
        }

        plugin.getFileManager().saveConfig("holograms.yml");
    }

    private Location parseLocation(ConfigurationSection section, String path) {
        String worldName = section.getString(path + ".world");
        if (worldName == null) return null;
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        double x = section.getDouble(path + ".x");
        double y = section.getDouble(path + ".y");
        double z = section.getDouble(path + ".z");
        return new Location(world, x, y, z);
    }

    @Getter
    public static class HologramData {
        private final String name;
        private final HologramType type;
        private final String assetId;
        private final Location location;
        private final boolean interactive;
        private String interactionUUID;

        public HologramData(String name, HologramType type, String assetId, Location location, boolean interactive, String interactionUUID) {
            this.name = name;
            this.type = type;
            this.assetId = assetId;
            this.location = location;
            this.interactive = interactive;
            this.interactionUUID = interactionUUID;
        }

        public void setInteractionUUID(String uuid) {
            this.interactionUUID = uuid;
        }
    }

    public enum HologramType {
        LEADERBOARD_TRADERS,
        LEADERBOARD_PROFIT,
        ASSET_PRICE,
        MARKET_OVERVIEW,
        CUSTOM;

        public static HologramType fromString(String s) {
            if (s == null) return CUSTOM;
            try { return valueOf(s.toUpperCase()); } catch (IllegalArgumentException e) { return CUSTOM; }
        }
    }
}