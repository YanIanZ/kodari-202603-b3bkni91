package com.nindy.broker.api.hook;

import com.nindy.broker.Broker;
import lombok.Getter;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

@Getter
public class HookManager {
    
    private final Broker plugin;
    private Economy economy;
    private boolean placeholderAPI;
    
    public HookManager(Broker plugin) {
        this.plugin = plugin;
    }
    
    public void loadHooks() {
        setupEconomy();
        setupPlaceholderAPI();
    }
    
    private void setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().warning("Vault not found! Economy features disabled.");
            return;
        }
        
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            plugin.getLogger().warning("No economy provider found! Economy features disabled.");
            return;
        }
        
        economy = rsp.getProvider();
        plugin.getLogger().info("Hooked into Vault economy: " + economy.getName());
    }
    
    private void setupPlaceholderAPI() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            placeholderAPI = true;
            new PlaceholderHook(plugin).register();
            plugin.getLogger().info("Hooked into PlaceholderAPI");
        }
    }
    
    public void unloadHooks() {
        economy = null;
        placeholderAPI = false;
    }
    
    public boolean hasEconomy() {
        return economy != null;
    }
}