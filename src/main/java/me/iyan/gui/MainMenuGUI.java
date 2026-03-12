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
import java.util.List;

public class MainMenuGUI extends InventoryGUI {

    private final Broker plugin;
    private final Player viewer;

    public MainMenuGUI(Broker plugin, Player viewer) {
        this.plugin = plugin;
        this.viewer = viewer;
    }

    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 54, plugin.getMessageManager().colorize("&0&lBroker Trading Platform"));
    }

    @Override
    public void decorate(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());

        ItemStack border = XMaterial.matchXMaterial("LIGHT_BLUE_STAINED_GLASS_PANE").map(XMaterial::parseItem).orElse(null);
        if (border != null) {
            ItemMeta bm = border.getItemMeta();
            if (bm != null) {
                bm.setDisplayName(" ");
                border.setItemMeta(bm);
            }
        }
        int[] borderSlots = {0,1,2,3,4,5,6,7,8,9,17,18,26,27,35,36,44,45,46,47,48,49,50,51,52,53};
        for (int slot : borderSlots) {
            if (border != null) getInventory().setItem(slot, border.clone());
        }

        addButton(20, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("GOLD_INGOT").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&e&lStart Trading"));
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7Open a position on any asset"),
                            plugin.getMessageManager().colorize("&7and profit from price movements."),
                            "",
                            plugin.getMessageManager().colorize("&eClick to open trading menu")
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {
                Player clicker = (Player) event.getWhoClicked();
                plugin.getGuiManager().openGUI(clicker, "market");
            })
        );

        double portfolioValue = plugin.getTradingManager().calculatePortfolioValue(player.getUniqueId());
        int posCount = data.getPositions().size();

        addButton(22, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("WRITABLE_BOOK").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&a&lMy Portfolio"));
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7View your open positions"),
                            plugin.getMessageManager().colorize("&7and trading history."),
                            "",
                            plugin.getMessageManager().colorize("&aActive Positions: &e" + posCount),
                            plugin.getMessageManager().colorize("&aTotal Value: &e$" + String.format("%.2f", portfolioValue)),
                            "",
                            plugin.getMessageManager().colorize("&eClick to view portfolio")
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {
                Player clicker = (Player) event.getWhoClicked();
                plugin.getGuiManager().openGUI(clicker, "portfolio");
            })
        );

        String marketStatus = plugin.getTradingManager().isMarketOpen() ? "&aOPEN" : "&cCLOSED";
        addButton(24, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("COMPASS").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&b&lMarket Overview"));
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7View real-time prices and"),
                            plugin.getMessageManager().colorize("&7market statistics."),
                            "",
                            plugin.getMessageManager().colorize("&aMarket Status: " + marketStatus),
                            "",
                            plugin.getMessageManager().colorize("&eClick to view market")
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {
                Player clicker = (Player) event.getWhoClicked();
                plugin.getGuiManager().openGUI(clicker, "market");
            })
        );

        double unrealizedPnL = plugin.getTradingManager().calculateUnrealizedPnL(player.getUniqueId());
        double totalWorth = data.getBalance() + portfolioValue;
        addButton(30, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("SUNFLOWER").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&6&lYour Balance"));
                        String pnlColor = unrealizedPnL >= 0 ? "&a+" : "&c";
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7Available: &e$" + String.format("%.2f", data.getBalance())),
                            plugin.getMessageManager().colorize("&7In Positions: &e$" + String.format("%.2f", portfolioValue)),
                            plugin.getMessageManager().colorize("&7Total Worth: &e$" + String.format("%.2f", totalWorth)),
                            "",
                            plugin.getMessageManager().colorize("&7Unrealized PnL: " + pnlColor + "$" + String.format("%.2f", Math.abs(unrealizedPnL))),
                            plugin.getMessageManager().colorize("&7Net Profit: &e$" + String.format("%.2f", data.getNetProfit()))
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {})
        );

        addButton(32, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("PAPER").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&d&lTransaction History"));
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7View your recent trades"),
                            plugin.getMessageManager().colorize("&7and transaction logs."),
                            "",
                            plugin.getMessageManager().colorize("&eClick to view history")
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {
                Player clicker = (Player) event.getWhoClicked();
                plugin.getGuiManager().openGUI(clicker, "transactions");
            })
        );

        addButton(40, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("NETHER_STAR").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&e&lLeaderboard"));
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7View top traders and"),
                            plugin.getMessageManager().colorize("&7most profitable players."),
                            "",
                            plugin.getMessageManager().colorize("&eClick to view leaderboard")
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {
                Player clicker = (Player) event.getWhoClicked();
                plugin.getGuiManager().openGUI(clicker, "leaderboard");
            })
        );

        super.decorate(player);
    }
}