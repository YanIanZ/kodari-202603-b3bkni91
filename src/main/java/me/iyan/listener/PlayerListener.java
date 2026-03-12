package me.iyan.listener;

import me.iyan.Broker;
import me.iyan.data.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    private final Broker plugin;

    public PlayerListener(Broker plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
            if (data.isBannedNow()) {
                plugin.getServer().getScheduler().runTask(plugin, () ->
                    player.sendMessage(plugin.getMessageManager().colorize("&c&l[BROKER] &cYour trading account is banned: &7" + data.getBanReason()))
                );
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
            plugin.getDataManager().savePlayerData(player.getUniqueId(), data);
        });
    }
}