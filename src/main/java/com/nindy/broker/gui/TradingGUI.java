package com.nindy.broker.gui;

import com.nindy.broker.Broker;
import com.nindy.broker.api.gui.InventoryButton;
import com.nindy.broker.api.gui.InventoryGUI;
import com.nindy.broker.market.Asset;
import com.nindy.broker.market.TradeResult;
import com.cryptomorin.xseries.XMaterial;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TradingGUI extends InventoryGUI {
    
    private final Broker plugin;
    private final Player player;
    private Asset selectedAsset;
    
    public TradingGUI(Broker plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        List<Asset> assets = new ArrayList<>(plugin.getTradingManager().getAllAssets());
        if (!assets.isEmpty()) {
            selectedAsset = assets.get(0);
        }
    }
    
    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 54, plugin.getMessageManager().colorize("&6&lBroker &8| &eTrade"));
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
        
        List<Asset> assets = new ArrayList<>(plugin.getTradingManager().getAllAssets());
        int[] assetSlots = {10, 13, 16};
        
        for (int i = 0; i < assets.size() && i < assetSlots.length; i++) {
            final Asset asset = assets.get(i);
            final int slot = assetSlots[i];
            boolean isSelected = selectedAsset != null && selectedAsset.getId().equals(asset.getId());
            
            addButton(slot, new InventoryButton()
                .creator(p -> {
                    String mat = isSelected ? "GOLD_BLOCK" : "GOLD_INGOT";
                    ItemStack item = XMaterial.matchXMaterial(mat).map(XMaterial::parseItem).orElse(new ItemStack(org.bukkit.Material.STONE));
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName(plugin.getMessageManager().colorize((isSelected ? "&6&l" : "&e") + asset.getDisplayName()));
                    List<String> lore = new ArrayList<>();
                    lore.add(plugin.getMessageManager().colorize("&7Price: &f" + String.format("%.2f", asset.getPrice())));
                    if (isSelected) lore.add(plugin.getMessageManager().colorize("&a✔ Selected"));
                    else lore.add(plugin.getMessageManager().colorize("&eClick to select"));
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                    return item;
                })
                .consumer(event -> {
                    selectedAsset = asset;
                    player.closeInventory();
                    plugin.getGuiManager().openGUI(player, "trading");
                })
            );
        }
        
        double[] amounts = {1, 5, 10, 50, 100};
        int[] buySlots = {28, 29, 30, 31, 32};
        int[] sellSlots = {37, 38, 39, 40, 41};
        
        for (int i = 0; i < amounts.length; i++) {
            final double amount = amounts[i];
            final int buySlot = buySlots[i];
            final int sellSlot = sellSlots[i];
            
            addButton(buySlot, new InventoryButton()
                .creator(p -> {
                    ItemStack item = XMaterial.matchXMaterial("LIME_STAINED_GLASS_PANE").map(XMaterial::parseItem).orElse(new ItemStack(org.bukkit.Material.STONE));
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName(plugin.getMessageManager().colorize("&a&lBUY " + (int) amount));
                    List<String> lore = new ArrayList<>();
                    if (selectedAsset != null) {
                        lore.add(plugin.getMessageManager().colorize("&7Cost: &f" + String.format("%.2f", selectedAsset.getPrice() * amount)));
                    }
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                    return item;
                })
                .consumer(event -> {
                    if (selectedAsset == null) {
                        player.sendMessage(plugin.getMessageManager().colorize("&cNo asset selected."));
                        return;
                    }
                    TradeResult result = plugin.getTradingManager().buyAsset(player.getUniqueId(), selectedAsset.getId(), amount);
                    String color = result.isSuccess() ? "&a" : "&c";
                    player.sendMessage(plugin.getMessageManager().colorize(color + result.getMessage()));
                    player.closeInventory();
                    plugin.getGuiManager().openGUI(player, "trading");
                })
            );
            
            addButton(sellSlot, new InventoryButton()
                .creator(p -> {
                    ItemStack item = XMaterial.matchXMaterial("RED_STAINED_GLASS_PANE").map(XMaterial::parseItem).orElse(new ItemStack(org.bukkit.Material.STONE));
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName(plugin.getMessageManager().colorize("&c&lSELL " + (int) amount));
                    List<String> lore = new ArrayList<>();
                    if (selectedAsset != null) {
                        lore.add(plugin.getMessageManager().colorize("&7Value: &f" + String.format("%.2f", selectedAsset.getPrice() * amount)));
                    }
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                    return item;
                })
                .consumer(event -> {
                    if (selectedAsset == null) {
                        player.sendMessage(plugin.getMessageManager().colorize("&cNo asset selected."));
                        return;
                    }
                    TradeResult result = plugin.getTradingManager().sellAsset(player.getUniqueId(), selectedAsset.getId(), amount);
                    String color = result.isSuccess() ? "&a" : "&c";
                    player.sendMessage(plugin.getMessageManager().colorize(color + result.getMessage()));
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