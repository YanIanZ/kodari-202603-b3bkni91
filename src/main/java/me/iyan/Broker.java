package me.iyan;

import lombok.Getter;
import me.iyan.command.BrokerCommand;
import me.iyan.listener.PlayerListener;
import me.iyan.nindyapi.NindyAPI;
import me.iyan.nindyapi.announcement.AnnouncementManager;
import me.iyan.nindyapi.command.CommandManager;
import me.iyan.nindyapi.config.FileManager;
import me.iyan.nindyapi.gui.GUIListener;
import me.iyan.nindyapi.gui.GUIManager;
import me.iyan.nindyapi.hologram.HologramManager;
import me.iyan.nindyapi.hook.HookManager;
import me.iyan.nindyapi.message.MessageManager;
import me.iyan.security.AccountManager;
import me.iyan.security.SecurityManager;
import me.iyan.market.*;
import me.iyan.leaderboard.LeaderboardManager;
import me.iyan.task.AsyncUpdateTask;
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
    private SecurityManager securityManager;
    private AccountManager accountManager;
    private LeaderboardManager leaderboardManager;
    private HologramManager hologramManager;
    private TransactionLogger transactionLogger;
    private AsyncUpdateTask asyncUpdateTask;
    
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
        
        this.securityManager = new SecurityManager(this);
        this.accountManager = new AccountManager(this);
        this.accountManager.loadAccounts();
        
        this.tradingManager = new TradingManager(this);
        this.tradingManager.loadAssets();
        
        this.transactionLogger = new TransactionLogger(this);
        
        this.marketScheduler = new MarketScheduler(this);
        this.marketScheduler.start();
        
        this.guiManager = new GUIManager(this);
        this.guiManager.loadGUIs();
        Bukkit.getPluginManager().registerEvents(new GUIListener(this.guiManager), this);
        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);
        
        this.hologramManager = new HologramManager(this);
        this.leaderboardManager = new LeaderboardManager(this);
        this.leaderboardManager.start();
        
        this.nindyAPI = new NindyAPI(this);
        
        this.commandManager = new CommandManager(this);
        this.commandManager.registerCommands();
        
        this.nindyAPI.getAnnouncementManager().startAnnouncements();
        
        this.asyncUpdateTask = new AsyncUpdateTask(this);
        this.asyncUpdateTask.start();
        
        long loadTime = System.currentTimeMillis() - startTime;
        getLogger().info("Broker enabled successfully! (" + loadTime + "ms)");
    }
    
    @Override
    public void onDisable() {
        if (this.asyncUpdateTask != null) {
            this.asyncUpdateTask.stop();
        }
        
        if (this.marketScheduler != null) {
            this.marketScheduler.stop();
        }
        
        if (this.leaderboardManager != null) {
            this.leaderboardManager.stop();
        }
        
        if (this.dataManager != null) {
            this.dataManager.saveAllData();
        }
        
        if (this.accountManager != null) {
            this.accountManager.saveAccounts();
        }
        
        if (this.transactionLogger != null) {
            this.transactionLogger.shutdown();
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
        this.accountManager.loadAccounts();
        
        if (this.marketScheduler != null) {
            this.marketScheduler.stop();
            this.marketScheduler.start();
        }
        
        if (this.leaderboardManager != null) {
            this.leaderboardManager.reload();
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