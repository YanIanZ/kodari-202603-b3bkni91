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

import java.util.Arrays;

public class MainMenuGUI extends InventoryGUI {
    
    private final Broker plugin;
    private final Player player;
    
    public MainMenuGUI(Broker plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }
    
    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 54, plugin.getMessageManager().colorize("&6&lBroker &8| &eMain Menu"));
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
        
        addButton(20, new InventoryButton()
            .creator(p -> createItem("GOLD_INGOT", "&6&lMarket", Arrays.asList("&7View all assets", "&7and current prices", "", "&eClick to open!")))
            .consumer(event -> {
                player.closeInventory();
                plugin.getGuiManager().openGUI(player, "market");
            })
        );
        
        addButton(22, new InventoryButton()
            .creator(p -> createItem("EMERALD", "&a&lTrade", Arrays.asList("&7Buy and sell assets", "&7on the market", "", "&eClick to open!")))
            .consumer(event -> {
                player.closeInventory();
                plugin.getGuiManager().openGUI(player, "trading");
            })
        );
        
        addButton(24, new InventoryButton()
            .creator(p -> createItem("BOOK", "&b&lPortfolio", Arrays.asList("&7View your positions", "&7and trade history", "", "&eClick to open!")))
            .consumer(event -> {
                player.closeInventory();
                plugin.getGuiManager().openGUI(player, "portfolio");
            })
        );
        
        addButton(49, new InventoryButton()
            .creator(p -> createItem("BARRIER", "&c&lClose", Arrays.asList("&7Close this menu")))
            .consumer(event -> player.closeInventory())
        );
        
        super.decorate(player);
    }
    
    private ItemStack createItem(String material, String name, java.util.List<String> lore) {
        ItemStack item = XMaterial.matchXMaterial(material).map(XMaterial::parseItem).orElse(new ItemStack(org.bukkit.Material.STONE));
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(plugin.getMessageManager().colorize(name));
        meta.setLore(lore.stream().map(l -> plugin.getMessageManager().colorize(l)).collect(java.util.stream.Collectors.toList()));
        item.setItemMeta(meta);
        return item;
    }
}