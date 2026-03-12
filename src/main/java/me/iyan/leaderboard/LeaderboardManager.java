package me.iyan.leaderboard;

import lombok.Getter;
import me.iyan.Broker;
import me.iyan.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
public class LeaderboardManager {

    private final Broker plugin;
    private BukkitTask task;
    private volatile List<LeaderboardEntry> topTraders;
    private volatile List<LeaderboardEntry> topProfit;

    public LeaderboardManager(Broker plugin) {
        this.plugin = plugin;
        this.topTraders = new ArrayList<>();
        this.topProfit = new ArrayList<>();
    }

    public void start() {
        if (task != null) task.cancel();
        task = plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, this::update, 200L, 200L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public void reload() {
        stop();
        start();
    }

    private void update() {
        Map<UUID, PlayerData> allData = plugin.getDataManager().getAllPlayerData();

        List<Map.Entry<UUID, PlayerData>> filtered = allData.entrySet().stream()
            .filter(e -> {
                OfflinePlayer op = Bukkit.getOfflinePlayer(e.getKey());
                return !op.isOp();
            })
            .collect(Collectors.toList());

        topTraders = filtered.stream()
            .sorted(Comparator.comparingInt((Map.Entry<UUID, PlayerData> e) -> e.getValue().getTotalTrades()).reversed())
            .limit(10)
            .map(e -> {
                OfflinePlayer op = Bukkit.getOfflinePlayer(e.getKey());
                String name = op.getName() != null ? op.getName() : e.getKey().toString().substring(0, 8);
                return new LeaderboardEntry(e.getKey(), name, e.getValue().getTotalTrades(), e.getValue().getNetProfit());
            })
            .collect(Collectors.toList());

        topProfit = filtered.stream()
            .sorted(Comparator.comparingDouble((Map.Entry<UUID, PlayerData> e) -> e.getValue().getNetProfit()).reversed())
            .limit(10)
            .map(e -> {
                OfflinePlayer op = Bukkit.getOfflinePlayer(e.getKey());
                String name = op.getName() != null ? op.getName() : e.getKey().toString().substring(0, 8);
                return new LeaderboardEntry(e.getKey(), name, e.getValue().getTotalTrades(), e.getValue().getNetProfit());
            })
            .collect(Collectors.toList());

        plugin.getServer().getScheduler().runTask(plugin, () ->
            plugin.getHologramManager().updateAll()
        );
    }

    @Getter
    public static class LeaderboardEntry {
        private final UUID uuid;
        private final String name;
        private final int trades;
        private final double profit;

        public LeaderboardEntry(UUID uuid, String name, int trades, double profit) {
            this.uuid = uuid;
            this.name = name;
            this.trades = trades;
            this.profit = profit;
        }
    }
}