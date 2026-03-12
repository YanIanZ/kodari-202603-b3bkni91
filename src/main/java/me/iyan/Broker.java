package me.iyan;

import lombok.Getter;
import me.iyan.command.BrokerCommand;
import me.iyan.leaderboard.LeaderboardManager;
import me.iyan.listener.HologramInteractListener;
import me.iyan.listener.PlayerListener;
import me.iyan.map.MapChartManager;
import me.iyan.market.DataManager;
import me.iyan.market.MarketScheduler;
import me.iyan.market.TradingManager;
import me.iyan.market.TransactionLogger;
import me.iyan.nindyapi.NindyAPI;
import me.iyan.nindyapi.command.CommandManager;
import me.iyan.nindyapi.config.FileManager;
import me.iyan.nindyapi.gui.GUIListener;
import me.iyan.nindyapi.gui.GUIManager;
import me.iyan.nindyapi.hologram.HologramManager;
import me.iyan.nindyapi.hook.HookManager;
import me.iyan.nindyapi.message.MessageManager;
import me.iyan.security.AccountManager;
import me.iyan.security.SecurityManager;
import me.iyan.task.AsyncUpdateTask;
import me.iyan.web.WebServer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class Broker extends JavaPlugin {

    private static Broker instance;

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
    private WebServer webServer;
    private MapChartManager mapChartManager;

    @Override
    public void onEnable() {
        instance = this;
        long start = System.currentTimeMillis();

        getLogger().info("Starting Broker Trading Platform...");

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

        this.hologramManager.spawnAll();

        Bukkit.getPluginManager().registerEvents(new HologramInteractListener(this), this);

        this.mapChartManager = new MapChartManager(this);

        this.nindyAPI = new NindyAPI(this);

        this.commandManager = new CommandManager(this);
        this.commandManager.registerCommands();

        this.nindyAPI.getAnnouncementManager().startAnnouncements();

        this.asyncUpdateTask = new AsyncUpdateTask(this);
        this.asyncUpdateTask.start();

        this.webServer = new WebServer(this);
        this.webServer.start();

        getLogger().info("Broker enabled in " + (System.currentTimeMillis() - start) + "ms | Assets: "
            + tradingManager.getAllAssets().size() + " | Addons: 0");
    }

    @Override
    public void onDisable() {
        if (asyncUpdateTask != null) asyncUpdateTask.stop();
        if (marketScheduler != null) marketScheduler.stop();
        if (leaderboardManager != null) leaderboardManager.stop();
        if (dataManager != null) dataManager.saveAllData();
        if (accountManager != null) accountManager.saveAccounts();
        if (transactionLogger != null) transactionLogger.shutdown();
        if (hologramManager != null) hologramManager.removeAll();
        if (webServer != null) webServer.stop();
        if (nindyAPI != null) {
            nindyAPI.getAnnouncementManager().stopAnnouncements();
            nindyAPI.getAddonManager().unregisterAll();
        }
        if (hookManager != null) hookManager.unloadHooks();

        getLogger().info("Broker disabled.");
    }

    public void reload() {
        fileManager.reloadAll();
        messageManager.load();
        tradingManager.loadAssets();
        dataManager.loadAllData();
        accountManager.loadAccounts();

        if (marketScheduler != null) { marketScheduler.stop(); marketScheduler.start(); }
        if (leaderboardManager != null) leaderboardManager.reload();
        if (webServer != null) { webServer.stop(); webServer.start(); }

        nindyAPI.getAnnouncementManager().stopAnnouncements();
        nindyAPI.getAnnouncementManager().startAnnouncements();
    }

    public static Broker getInstance() {
        return instance;
    }

    public NindyAPI getNindyAPI() {
        return nindyAPI;
    }

    public TradingManager getMarketManager() {
        return tradingManager;
    }
}