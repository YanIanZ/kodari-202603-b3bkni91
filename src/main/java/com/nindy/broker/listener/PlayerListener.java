package com.nindy.broker.listener;

import com.nindy.broker.Broker;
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
        plugin.getDataManager().loadPlayerData(event.getPlayer().getUniqueId());
    }
    
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getDataManager().savePlayerData(event.getPlayer().getUniqueId());
        plugin.getDataManager().unloadPlayerData(event.getPlayer().getUniqueId());
    }
}