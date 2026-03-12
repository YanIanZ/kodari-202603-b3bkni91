package me.iyan.nindyapi.gui;

import lombok.Getter;
import me.iyan.Broker;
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
    private final Map<String, String> registeredGUIs;

    public GUIManager(Broker plugin) {
        this.plugin = plugin;
        this.activeGUIs = new HashMap<>();
        this.registeredGUIs = new HashMap<>();
    }

    public void loadGUIs() {
        registeredGUIs.put("mainmenu", "me.iyan.gui.MainMenuGUI");
        registeredGUIs.put("trading", "me.iyan.gui.TradingGUI");
        registeredGUIs.put("portfolio", "me.iyan.gui.PortfolioGUI");
        registeredGUIs.put("market", "me.iyan.gui.MarketGUI");
        registeredGUIs.put("transactions", "me.iyan.gui.TransactionHistoryGUI");
        registeredGUIs.put("leaderboard", "me.iyan.gui.LeaderboardGUI");
        registeredGUIs.put("admin", "me.iyan.gui.AdminGUI");
    }

    public void openGUI(Player player, String guiName) {
        String className = registeredGUIs.get(guiName.toLowerCase());
        if (className == null) {
            player.sendMessage("&cGUI not found: " + guiName);
            return;
        }

        try {
            Class<?> guiClass = Class.forName(className);
            InventoryGUI gui = (InventoryGUI) guiClass.getDeclaredConstructor(Broker.class, Player.class).newInstance(plugin, player);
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