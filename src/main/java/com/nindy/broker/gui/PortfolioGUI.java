package com.nindy.broker.gui;

import com.nindy.broker.Broker;
import com.nindy.broker.api.gui.InventoryButton;
import com.nindy.broker.api.gui.InventoryGUI;
import com.nindy.broker.data.PlayerData;
import com.nindy.broker.data.Position;
import com.nindy.broker.market.Asset;
import com.cryptomorin.xseries.XMaterial;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class PortfolioGUI extends InventoryGUI {
    
    private final Broker plugin;
    private final Player player;
    
    public PortfolioGUI(Broker plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }
    
    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 54, plugin.getMessageManager().colorize("&6&lBroker &8| &ePortfolio"));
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
        
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        
        addButton(4, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("PLAYER_HEAD").map(XMaterial::parseItem).orElse(new ItemStack(org.bukkit.Material.STONE));
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(plugin.getMessageManager().colorize("&e&l" + player.getName() + "'s Portfolio"));
                List<String> lore = new ArrayList<>();
                lore.add(plugin.getMessageManager().colorize("&7Total Profit: &a+" + String.format("%.2f", data.getTotalProfit())));
                lore.add(plugin.getMessageManager().colorize("&7Total Loss: &c-" + String.format("%.2f", data.getTotalLoss())));
                lore.add(plugin.getMessageManager().colorize("&7Total Trades: &f" + data.getTotalTrades()));
                lore.add(plugin.getMessageManager().colorize("&7Open Positions: &f" + data.getPositions().size()));
                meta.setLore(lore);
                item.setItemMeta(meta);
                return item;
            })
            .consumer(event -> {})
        );
        
        List<Position> positions = data.getPositions();
        int slot = 19;
        for (int i = 0; i < positions.size() && slot < 44; i++, slot++) {
            final Position pos = positions.get(i);
            Asset asset = plugin.getTradingManager().getAsset(pos.getAssetId());
            if (asset == null) continue;
            
            double profit = pos.calculateProfit(asset.getPrice());
            String profitColor = profit >= 0 ? "&a" : "&c";
            String profitSign = profit >= 0 ? "+" : "";
            
            addButton(slot, new InventoryButton()
                .creator(p -> {
                    ItemStack item = XMaterial.matchXMaterial("GOLD_INGOT").map(XMaterial::parseItem).orElse(new ItemStack(org.bukkit.Material.STONE));
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName(plugin.getMessageManager().colorize("&e" + asset.getDisplayName()));
                    List<String> lore = new ArrayList<>();
                    lore.add(plugin.getMessageManager().colorize("&7Amount: &f" + String.format("%.4f", pos.getAmount())));
                    lore.add(plugin.getMessageManager().colorize("&7Entry Price: &f" + String.format("%.2f", pos.getEntryPrice())));
                    lore.add(plugin.getMessageManager().colorize("&7Current Price: &f" + String.format("%.2f", asset.getPrice())));
                    lore.add(plugin.getMessageManager().colorize("&7P/L: " + profitColor + profitSign + String.format("%.2f", profit)));
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                    return item;
                })
                .consumer(event -> {})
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