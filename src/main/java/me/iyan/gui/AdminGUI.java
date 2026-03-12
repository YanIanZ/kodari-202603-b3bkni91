package me.iyan.gui;

import com.cryptomorin.xseries.XMaterial;
import me.iyan.Broker;
import me.iyan.data.PlayerData;
import me.iyan.nindyapi.gui.InventoryButton;
import me.iyan.nindyapi.gui.InventoryGUI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

public class AdminGUI extends InventoryGUI {

    private final Broker plugin;
    private final Player viewer;

    public AdminGUI(Broker plugin, Player viewer) {
        this.plugin = plugin;
        this.viewer = viewer;
    }

    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 54, plugin.getMessageManager().colorize("&0&lAdmin Panel"));
    }

    @Override
    public void decorate(Player player) {
        ItemStack border = XMaterial.matchXMaterial("RED_STAINED_GLASS_PANE").map(XMaterial::parseItem).orElse(null);
        if (border != null) {
            ItemMeta bm = border.getItemMeta();
            if (bm != null) {
                bm.setDisplayName(" ");
                border.setItemMeta(bm);
            }
        }
        int[] borderSlots = {0,1,2,3,4,5,6,7,8,45,46,47,48,50,51,52,53};
        for (int slot : borderSlots) {
            if (border != null) getInventory().setItem(slot, border.clone());
        }

        Map<UUID, PlayerData> allData = plugin.getDataManager().getAllPlayerData();
        addButton(4, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("COMMAND_BLOCK").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&c&lAdmin Panel"));
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7Total Players: &e" + allData.size()),
                            plugin.getMessageManager().colorize("&7Market: " + (plugin.getTradingManager().isMarketOpen() ? "&aOPEN" : "&cCLOSED")),
                            plugin.getMessageManager().colorize("&7Assets: &e" + plugin.getTradingManager().getAllAssets().size()),
                            "",
                            plugin.getMessageManager().colorize("&7Use commands for admin actions:"),
                            plugin.getMessageManager().colorize("&e/broker ban <player> [reason]"),
                            plugin.getMessageManager().colorize("&e/broker unban <player>"),
                            plugin.getMessageManager().colorize("&e/broker lock <player>"),
                            plugin.getMessageManager().colorize("&e/broker unlock <player>"),
                            plugin.getMessageManager().colorize("&e/broker reset <player>")
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {})
        );

        int slot = 10;
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (slot > 43) break;
            final Player target = online;
            final int currentSlot = slot;

            addButton(currentSlot, new InventoryButton()
                .creator(p -> {
                    ItemStack item = XMaterial.matchXMaterial("PLAYER_HEAD").map(XMaterial::parseItem).orElse(null);
                    if (item != null) {
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            PlayerData td = plugin.getDataManager().getPlayerData(target.getUniqueId());
                            boolean banned = plugin.getAccountManager().isBanned(target.getUniqueId());
                            boolean locked = plugin.getAccountManager().isLocked(target.getUniqueId());
                            String statusColor = banned ? "&c[BANNED]" : locked ? "&6[LOCKED]" : "&a[ACTIVE]";

                            meta.setDisplayName(plugin.getMessageManager().colorize("&e" + target.getName() + " " + statusColor));
                            meta.setLore(Arrays.asList(
                                plugin.getMessageManager().colorize("&7Balance: &e$" + String.format("%.2f", td.getBalance())),
                                plugin.getMessageManager().colorize("&7Positions: &e" + td.getPositions().size()),
                                plugin.getMessageManager().colorize("&7Trades: &e" + td.getTotalTrades()),
                                plugin.getMessageManager().colorize("&7Net Profit: &e$" + String.format("%.2f", td.getNetProfit())),
                                "",
                                plugin.getMessageManager().colorize("&7Use commands to manage")
                            ));
                            item.setItemMeta(meta);
                        }
                    }
                    return item;
                })
                .consumer(event -> {})
            );
            slot++;
        }

        addButton(49, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("ARROW").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&cBack to Main Menu"));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {
                Player clicker = (Player) event.getWhoClicked();
                plugin.getGuiManager().openGUI(clicker, "mainmenu");
            })
        );

        super.decorate(player);
    }
}