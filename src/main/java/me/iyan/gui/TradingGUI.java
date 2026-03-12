package me.iyan.gui;

import com.cryptomorin.xseries.XMaterial;
import me.iyan.Broker;
import me.iyan.data.PositionType;
import me.iyan.market.Asset;
import me.iyan.market.TradeResult;
import me.iyan.nindyapi.gui.InventoryButton;
import me.iyan.nindyapi.gui.InventoryGUI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

public class TradingGUI extends InventoryGUI {

    private final Broker plugin;
    private final Player viewer;
    private final String assetId;

    public TradingGUI(Broker plugin, Player viewer, String assetId) {
        this.plugin = plugin;
        this.viewer = viewer;
        this.assetId = assetId;
    }

    @Override
    protected Inventory createInventory() {
        Asset asset = plugin.getTradingManager().getAsset(assetId);
        String title = asset != null ? plugin.getMessageManager().colorize("&0&lTrading: " + asset.getDisplayName()) : "Trading";
        return Bukkit.createInventory(null, 45, title);
    }

    @Override
    public void decorate(Player player) {
        Asset asset = plugin.getTradingManager().getAsset(assetId);
        if (asset == null) return;

        ItemStack border = XMaterial.matchXMaterial("GRAY_STAINED_GLASS_PANE").map(XMaterial::parseItem).orElse(null);
        if (border != null) {
            ItemMeta bm = border.getItemMeta();
            if (bm != null) {
                bm.setDisplayName(" ");
                border.setItemMeta(bm);
            }
        }
        int[] borderSlots = {0,1,2,3,5,6,7,8,9,17,18,26,27,35,36,37,38,39,41,42,43,44};
        for (int slot : borderSlots) {
            if (border != null) getInventory().setItem(slot, border.clone());
        }

        addButton(4, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial(asset.getIcon()).map(XMaterial::parseItem).orElse(
                    XMaterial.matchXMaterial("PAPER").map(XMaterial::parseItem).orElse(null)
                );
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize(asset.getDisplayName()));
                        double change = asset.getPriceChange();
                        String changeColor = change >= 0 ? "&a+" : "&c";
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7Current Price: &e$" + String.format("%.2f", asset.getPrice())),
                            plugin.getMessageManager().colorize("&7Base Price: &a$" + String.format("%.2f", asset.getBasePrice())),
                            plugin.getMessageManager().colorize("&7Change: " + changeColor + String.format("%.2f", change) + "%"),
                            "",
                            plugin.getMessageManager().colorize("&7Buy Volume: &a" + String.format("%.0f", asset.getBuyVolume())),
                            plugin.getMessageManager().colorize("&7Sell Volume: &c" + String.format("%.0f", asset.getSellVolume()))
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {})
        );

        double[] buyAmounts = {10, 50, 100, 500};
        int[] buySlots = {19, 20, 21, 22};
        for (int i = 0; i < buyAmounts.length; i++) {
            final double amount = buyAmounts[i];
            addButton(buySlots[i], new InventoryButton()
                .creator(p -> {
                    ItemStack item = XMaterial.matchXMaterial("LIME_CONCRETE").map(XMaterial::parseItem).orElse(null);
                    if (item != null) {
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            meta.setDisplayName(plugin.getMessageManager().colorize("&a&lBUY - $" + String.format("%.0f", amount)));
                            meta.setLore(Arrays.asList(
                                plugin.getMessageManager().colorize("&7Open a long position"),
                                plugin.getMessageManager().colorize("&7Investment: &e$" + String.format("%.0f", amount)),
                                "",
                                plugin.getMessageManager().colorize("&eClick to buy")
                            ));
                            item.setItemMeta(meta);
                        }
                    }
                    return item;
                })
                .consumer(event -> {
                    Player clicker = (Player) event.getWhoClicked();
                    executeTrade(clicker, amount, PositionType.BUY);
                })
            );
        }

        double[] sellAmounts = {10, 50, 100, 500};
        int[] sellSlots = {28, 29, 30, 31};
        for (int i = 0; i < sellAmounts.length; i++) {
            final double amount = sellAmounts[i];
            addButton(sellSlots[i], new InventoryButton()
                .creator(p -> {
                    ItemStack item = XMaterial.matchXMaterial("RED_CONCRETE").map(XMaterial::parseItem).orElse(null);
                    if (item != null) {
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            meta.setDisplayName(plugin.getMessageManager().colorize("&c&lSELL - $" + String.format("%.0f", amount)));
                            meta.setLore(Arrays.asList(
                                plugin.getMessageManager().colorize("&7Open a short position"),
                                plugin.getMessageManager().colorize("&7Investment: &e$" + String.format("%.0f", amount)),
                                "",
                                plugin.getMessageManager().colorize("&eClick to sell")
                            ));
                            item.setItemMeta(meta);
                        }
                    }
                    return item;
                })
                .consumer(event -> {
                    Player clicker = (Player) event.getWhoClicked();
                    executeTrade(clicker, amount, PositionType.SELL);
                })
            );
        }

        addButton(40, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("ARROW").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&cBack to Market"));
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

        super.decorate(player);
    }

    private void executeTrade(Player player, double amount, PositionType type) {
        if (!plugin.getSecurityManager().canTrade(player.getUniqueId())) {
            player.sendMessage(plugin.getMessageManager().colorize("&cPlease wait before trading again!"));
            return;
        }

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            TradeResult result = plugin.getTradingManager().openPosition(player.getUniqueId(), assetId, amount, type);
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (result.isSuccess()) {
                    player.sendMessage(plugin.getMessageManager().colorize("&a" + result.getMessage()));
                    decorate(player);
                } else {
                    player.sendMessage(plugin.getMessageManager().colorize("&c" + result.getMessage()));
                }
            });
        });
    }
}