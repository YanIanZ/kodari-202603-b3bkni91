package me.iyan.nindyapi.gui;

import lombok.Getter;
import me.iyan.Broker;
import me.iyan.gui.MainMenuGUI;
import me.iyan.gui.TradingGUI;
import me.iyan.gui.PortfolioGUI;
import me.iyan.gui.MarketGUI;
import me.iyan.gui.TransactionHistoryGUI;
import me.iyan.gui.LeaderboardGUI;
import me.iyan.gui.AdminGUI;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;

@Getter
public class GUIManager {
    
    private final Broker plugin;
    private final Map<Inventory, InventoryHandler> activeGUIs;
    private final Map<String, Class<? extends InventoryGUI>> registeredGUIs;
    
    public GUIManager(Broker plugin) {
        this.plugin = plugin;
        this.activeGUIs = new HashMap<>();
        this.registeredGUIs = new HashMap<>();
    }
    
    public void loadGUIs() {
        registeredGUIs.put("mainmenu", MainMenuGUI.class);
        registeredGUIs.put("trading", TradingGUI.class);
        registeredGUIs.put("portfolio", PortfolioGUI.class);
        registeredGUIs.put("market", MarketGUI.class);
        registeredGUIs.put("transactions", TransactionHistoryGUI.class);
        registeredGUIs.put("leaderboard", LeaderboardGUI.class);
        registeredGUIs.put("admin", AdminGUI.class);
    }
    
    public void openGUI(Player player, String guiName) {
        Class<? extends InventoryGUI> guiClass = registeredGUIs.get(guiName.toLowerCase());
        if (guiClass == null) {
            player.sendMessage("&cGUI not found: " + guiName);
            return;
        }
        
        try {
            InventoryGUI gui = guiClass.getDeclaredConstructor(Broker.class, Player.class).newInstance(plugin, player);
            openGUI(gui, player);
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to open GUI: " + guiName);
            e.printStackTrace();
        }
    }
    
    public void openGUI(InventoryGUI gui, Player player) {
        Inventory inventory = gui.getInventory();
        activeGUIs.put(inventory, gui);
        player.openInventory(inventory);
    }
    
    public void handleClick(InventoryClickEvent event) {
        InventoryHandler handler = activeGUIs.get(event.getInventory());
        if (handler != null) {
            handler.onClick(event);
        }
    }
    
    public void handleOpen(InventoryOpenEvent event) {
        InventoryHandler handler = activeGUIs.get(event.getInventory());
        if (handler != null) {
            handler.onOpen(event);
        }
    }
    
    public void handleClose(InventoryCloseEvent event) {
        Inventory inventory = event.getInventory();
        InventoryHandler handler = activeGUIs.get(inventory);
        if (handler != null) {
            handler.onClose(event);
            activeGUIs.remove(inventory);
        }
    }
    
    public void closeAll() {
        activeGUIs.keySet().forEach(inv -> 
            inv.getViewers().forEach(viewer -> viewer.closeInventory())
        );
        activeGUIs.clear();
    }
    
    public void refreshAllGUIs() {
        activeGUIs.forEach((inv, handler) -> {
            if (handler instanceof InventoryGUI gui) {
                inv.getViewers().forEach(viewer -> {
                    if (viewer instanceof Player player) {
                        plugin.getServer().getScheduler().runTask(plugin, () -> gui.refresh(player));
                    }
                });
            }
        });
    }
}