package com.nindy.broker.gui;

import com.nindy.broker.Broker;
import com.nindy.broker.api.gui.InventoryButton;
import com.nindy.broker.api.gui.InventoryGUI;
import com.nindy.broker.market.Asset;
import com.cryptomorin.xseries.XMaterial;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MarketGUI extends InventoryGUI {
    
    private final Broker plugin;
    private final Player player;
    
    public MarketGUI(Broker plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }
    
    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 54, plugin.getMessageManager().colorize("&6&lBroker &8| &eMarket"));
    }
    
    @Override
    public void decorate(Player player) {
        ItemStack filler = XMaterial.matchXMaterial("GRAY_STAINED_GLASS_PANE").map(XMaterial::parseItem).orElse(new ItemStack(org.bukkit.Material.AIR));
        if (filler.getType() != org.bukkit.Material.AIR) {
            ItemMeta fillerMeta = filler.getItemMeta();
            fillerMeta.setDisplayName(" ");
            filler.setItemMeta(fillerMeta);
            for (int i = 0; i < 54; i++) {
                getInventory().setItem(i, filler);
            }
        }
        
        boolean marketOpen = plugin.getMarketScheduler().isMarketOpen();
        String statusColor = marketOpen ? "&a" : "&c";
        String statusText = marketOpen ? "OPEN" : "CLOSED";
        
        addButton(4, new InventoryButton()
            .creator(p -> {
                ItemStack status = XMaterial.matchXMaterial(marketOpen ? "LIME_DYE" : "RED_DYE").map(XMaterial::parseItem).orElse(new ItemStack(org.bukkit.Material.STONE));
                ItemMeta meta = status.getItemMeta();
                meta.setDisplayName(plugin.getMessageManager().colorize(statusColor + "&lMarket Status: " + statusText));
                meta.setLore(Arrays.asList(
                    plugin.getMessageManager().colorize("&7Trading hours: Mon-Fri"),
                    plugin.getMessageManager().colorize("&7Weekends: Closed")
                ));
                status.setItemMeta(meta);
                return status;
            })
            .consumer(event -> {})
        );
        
        List<Asset> assets = new ArrayList<>(plugin.getTradingManager().getAllAssets());
        int[] slots = {19, 22, 25};
        
        for (int i = 0; i < assets.size() && i < slots.length; i++) {
            final Asset asset = assets.get(i);
            final int slot = slots[i];
            
            String changeColor = asset.getPriceChangePercent() >= 0 ? "&a" : "&c";
            String changeSign = asset.getPriceChangePercent() >= 0 ? "+" : "";
            
            addButton(slot, new InventoryButton()
                .creator(p -> {
                    ItemStack item = XMaterial.matchXMaterial("GOLD_NUGGET").map(XMaterial::parseItem).orElse(new ItemStack(org.bukkit.Material.STONE));
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName(plugin.getMessageManager().colorize("&e&l" + asset.getDisplayName()));
                    List<String> lore = new ArrayList<>();
                    lore.add(plugin.getMessageManager().colorize("&7Price: &f" + String.format("%.2f", asset.getPrice())));
                    lore.add(plugin.getMessageManager().colorize("&7Change: " + changeColor + changeSign + String.format("%.2f", asset.getPriceChangePercent()) + "%"));
                    lore.add("");
                    lore.add(plugin.getMessageManager().colorize("&eClick to trade!"));
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                    return item;
                })
                .consumer(event -> {
                    player.closeInventory();
                    plugin.getGuiManager().openGUI(player, "trading");
                })
            );
        }
        
        addButton(49, new InventoryButton()
            .creator(p -> {
                ItemStack back = XMaterial.matchXMaterial("ARROW").map(XMaterial::parseItem).orElse(new ItemStack(org.bukkit.Material.STONE));
                ItemMeta meta = back.getItemMeta();
                meta.setDisplayName(plugin.getMessageManager().colorize("&7Back to Menu"));
                back.setItemMeta(meta);
                return back;
            })
            .consumer(event -> {
                player.closeInventory();
                plugin.getGuiManager().openGUI(player, "mainmenu");
            })
        );
        
        super.decorate(player);
    }
}