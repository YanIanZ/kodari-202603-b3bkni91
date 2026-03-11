package com.nindy.broker;

import com.nindy.broker.api.NindyAPI;
import com.nindy.broker.api.command.CommandManager;
import com.nindy.broker.api.config.FileManager;
import com.nindy.broker.api.hook.HookManager;
import com.nindy.broker.api.message.MessageManager;
import com.nindy.broker.market.DataManager;
import com.nindy.broker.market.MarketScheduler;
import com.nindy.broker.market.TradingManager;
import com.nindy.broker.api.gui.GUIListener;
import com.nindy.broker.api.gui.GUIManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class Broker extends JavaPlugin {
    
    private NindyAPI nindyAPI;
    private FileManager fileManager;
    private MessageManager messageManager;
    private HookManager hookManager;
    private GUIManager guiManager;
    private TradingManager tradingManager;
    private MarketScheduler marketScheduler;
    private DataManager dataManager;
    private CommandManager commandManager;
    
    @Override
    public void onEnable() {
        long startTime = System.currentTimeMillis();
        
        getLogger().info("Initializing Broker Trading Platform...");
        
        this.fileManager = new FileManager(this);
        this.fileManager.loadFiles();
        
        this.messageManager = new MessageManager(this);
        this.messageManager.load();
        
        this.hookManager = new HookManager(this);
        this.hookManager.loadHooks();
        
        this.dataManager = new DataManager(this);
        this.dataManager.loadAllData();
        
        this.tradingManager = new TradingManager(this);
        this.tradingManager.loadAssets();
        
        this.marketScheduler = new MarketScheduler(this);
        this.marketScheduler.start();
        
        this.guiManager = new GUIManager(this);
        this.guiManager.loadGUIs();
        Bukkit.getPluginManager().registerEvents(new GUIListener(this.guiManager), this);
        
        this.nindyAPI = new NindyAPI(this);
        
        this.commandManager = new CommandManager(this);
        this.commandManager.registerCommands();
        
        this.nindyAPI.getAnnouncementManager().startAnnouncements();
        
        long loadTime = System.currentTimeMillis() - startTime;
        getLogger().info("Broker enabled successfully! (" + loadTime + "ms)");
    }
    
    @Override
    public void onDisable() {
        if (this.marketScheduler != null) {
            this.marketScheduler.stop();
        }
        
        if (this.dataManager != null) {
            this.dataManager.saveAllData();
        }
        
        if (this.nindyAPI != null) {
            this.nindyAPI.getAnnouncementManager().stopAnnouncements();
        }
        
        if (this.hookManager != null) {
            this.hookManager.unloadHooks();
        }
        
        getLogger().info("Broker disabled successfully!");
    }
    
    public void reload() {
        this.fileManager.reloadAll();
        this.tradingManager.loadAssets();
        this.dataManager.loadAllData();
        
        if (this.marketScheduler != null) {
            this.marketScheduler.stop();
            this.marketScheduler.start();
        }
        
        this.nindyAPI.getAnnouncementManager().stopAnnouncements();
        this.nindyAPI.getAnnouncementManager().startAnnouncements();
    }
    
    public NindyAPI getApi() {
        return nindyAPI;
    }
    
    public TradingManager getMarketManager() {
        return tradingManager;
    }
}