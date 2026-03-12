package me.iyan.gui;

import com.cryptomorin.xseries.XMaterial;
import me.iyan.Broker;
import me.iyan.leaderboard.LeaderboardManager;
import me.iyan.nindyapi.gui.InventoryButton;
import me.iyan.nindyapi.gui.InventoryGUI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class LeaderboardGUI extends InventoryGUI {

    private final Broker plugin;
    private final Player viewer;

    public LeaderboardGUI(Broker plugin, Player viewer) {
        this.plugin = plugin;
        this.viewer = viewer;
    }

    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 54, plugin.getMessageManager().colorize("&0&lLeaderboard"));
    }

    @Override
    public void decorate(Player player) {
        ItemStack border = XMaterial.matchXMaterial("YELLOW_STAINED_GLASS_PANE").map(XMaterial::parseItem).orElse(null);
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

        addButton(4, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("GOLDEN_HELMET").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&e&l⭐ Leaderboard ⭐"));
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7Left: Top Traders"),
                            plugin.getMessageManager().colorize("&7Right: Most Profit"),
                            "",
                            plugin.getMessageManager().colorize("&7Updates every 10 seconds"),
                            plugin.getMessageManager().colorize("&7OP players are hidden")
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {})
        );

        List<LeaderboardManager.LeaderboardEntry> topTraders = plugin.getLeaderboardManager().getTopTraders();
        for (int i = 0; i < topTraders.size() && i < 10; i++) {
            LeaderboardManager.LeaderboardEntry entry = topTraders.get(i);
            final int rank = i + 1;
            final int slot = 10 + i;

            addButton(slot, new InventoryButton()
                .creator(p -> {
                    String matName = rank <= 3 ? "GOLD_INGOT" : "IRON_INGOT";
                    ItemStack item = XMaterial.matchXMaterial(matName).map(XMaterial::parseItem).orElse(null);
                    if (item != null) {
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            meta.setDisplayName(plugin.getMessageManager().colorize("&e#" + rank + " &f" + entry.getName()));
                            meta.setLore(Arrays.asList(
                                plugin.getMessageManager().colorize("&7Total Trades: &a" + entry.getTrades()),
                                plugin.getMessageManager().colorize("&7Net Profit: &e$" + String.format("%.2f", entry.getProfit()))
                            ));
                            item.setItemMeta(meta);
                        }
                    }
                    return item;
                })
                .consumer(event -> {})
            );
        }

        List<LeaderboardManager.LeaderboardEntry> topProfit = plugin.getLeaderboardManager().getTopProfit();
        for (int i = 0; i < topProfit.size() && i < 10; i++) {
            LeaderboardManager.LeaderboardEntry entry = topProfit.get(i);
            final int rank = i + 1;
            final int slot = 28 + i;

            addButton(slot, new InventoryButton()
                .creator(p -> {
                    String matName = rank <= 3 ? "DIAMOND" : "EMERALD";
                    ItemStack item = XMaterial.matchXMaterial(matName).map(XMaterial::parseItem).orElse(null);
                    if (item != null) {
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            String profitColor = entry.getProfit() >= 0 ? "&a+" : "&c";
                            meta.setDisplayName(plugin.getMessageManager().colorize("&6#" + rank + " &f" + entry.getName()));
                            meta.setLore(Arrays.asList(
                                plugin.getMessageManager().colorize("&7Net Profit: " + profitColor + "$" + String.format("%.2f", Math.abs(entry.getProfit()))),
                                plugin.getMessageManager().colorize("&7Total Trades: &e" + entry.getTrades())
                            ));
                            item.setItemMeta(meta);
                        }
                    }
                    return item;
                })
                .consumer(event -> {})
            );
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