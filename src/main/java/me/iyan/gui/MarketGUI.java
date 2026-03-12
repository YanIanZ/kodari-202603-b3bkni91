package me.iyan.gui;

import com.cryptomorin.xseries.XMaterial;
import me.iyan.Broker;
import me.iyan.market.Asset;
import me.iyan.nindyapi.gui.InventoryButton;
import me.iyan.nindyapi.gui.InventoryGUI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MarketGUI extends InventoryGUI {

    private final Broker plugin;
    private final Player viewer;

    public MarketGUI(Broker plugin, Player viewer) {
        this.plugin = plugin;
        this.viewer = viewer;
    }

    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 45, plugin.getMessageManager().colorize("&0&lMarket Overview"));
    }

    @Override
    public void decorate(Player player) {
        ItemStack border = XMaterial.matchXMaterial("CYAN_STAINED_GLASS_PANE").map(XMaterial::parseItem).orElse(null);
        if (border != null) {
            ItemMeta bm = border.getItemMeta();
            if (bm != null) {
                bm.setDisplayName(" ");
                border.setItemMeta(bm);
            }
        }
        int[] borderSlots = {0,1,2,3,4,5,6,7,8,36,37,38,39,41,42,43,44};
        for (int slot : borderSlots) {
            if (border != null) getInventory().setItem(slot, border.clone());
        }

        String status = plugin.getTradingManager().isMarketOpen() ? "&aOPEN" : "&cCLOSED";
        addButton(4, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("CLOCK").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&b&lMarket Status"));
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7Status: " + status),
                            "",
                            plugin.getMessageManager().colorize("&7Markets operate:"),
                            plugin.getMessageManager().colorize("&aMonday - Friday"),
                            plugin.getMessageManager().colorize("&cWeekends Closed")
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {})
        );

        int slot = 19;
        for (Asset asset : plugin.getTradingManager().getAllAssets()) {
            if (slot > 25) break;
            final int currentSlot = slot;
            final Asset currentAsset = asset;

            addButton(currentSlot, new InventoryButton()
                .creator(p -> {
                    ItemStack item = XMaterial.matchXMaterial(currentAsset.getIcon()).map(XMaterial::parseItem).orElse(
                        XMaterial.matchXMaterial("PAPER").map(XMaterial::parseItem).orElse(null)
                    );
                    if (item != null) {
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            meta.setDisplayName(plugin.getMessageManager().colorize(currentAsset.getDisplayName()));
                            List<String> lore = new ArrayList<>();
                            lore.add(plugin.getMessageManager().colorize("&7Symbol: &e" + currentAsset.getSymbol()));
                            lore.add(plugin.getMessageManager().colorize("&7Price: &e$" + String.format("%.2f", currentAsset.getPrice())));
                            lore.add(plugin.getMessageManager().colorize("&7Base: &a$" + String.format("%.2f", currentAsset.getBasePrice())));
                            double change = currentAsset.getPriceChange();
                            String changeColor = change >= 0 ? "&a+" : "&c";
                            lore.add(plugin.getMessageManager().colorize("&7Change: " + changeColor + String.format("%.2f", change) + "%"));
                            lore.add("");
                            for (String desc : currentAsset.getDescription()) {
                                lore.add(plugin.getMessageManager().colorize(desc));
                            }
                            lore.add("");
                            lore.add(plugin.getMessageManager().colorize("&eClick to trade"));
                            meta.setLore(lore);
                            item.setItemMeta(meta);
                        }
                    }
                    return item;
                })
                .consumer(event -> {
                    Player clicker = (Player) event.getWhoClicked();
                    TradingGUI tradingGUI = new TradingGUI(plugin, clicker, currentAsset.getId());
                    plugin.getGuiManager().openGUI(tradingGUI, clicker);
                })
            );
            slot += 2;
        }

        addButton(40, new InventoryButton()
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