package com.nindy.broker.listener;

import com.nindy.broker.Broker;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;

public class GUIListener implements Listener {
    
    private final Broker plugin;
    
    public GUIListener(Broker plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        plugin.getGuiManager().handleClick(event);
    }
    
    @EventHandler
    public void onOpen(InventoryOpenEvent event) {
        plugin.getGuiManager().handleOpen(event);
    }
    
    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        plugin.getGuiManager().handleClose(event);
    }
}