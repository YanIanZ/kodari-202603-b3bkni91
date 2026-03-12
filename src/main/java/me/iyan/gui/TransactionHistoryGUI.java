package me.iyan.gui;

import com.cryptomorin.xseries.XMaterial;
import me.iyan.Broker;
import me.iyan.data.PlayerData;
import me.iyan.data.Transaction;
import me.iyan.data.TransactionType;
import me.iyan.nindyapi.gui.InventoryButton;
import me.iyan.nindyapi.gui.InventoryGUI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class TransactionHistoryGUI extends InventoryGUI {

    private final Broker plugin;
    private final Player viewer;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MM/dd HH:mm");

    public TransactionHistoryGUI(Broker plugin, Player viewer) {
        this.plugin = plugin;
        this.viewer = viewer;
    }

    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 54, plugin.getMessageManager().colorize("&0&lTransaction History"));
    }

    @Override
    public void decorate(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());

        ItemStack border = XMaterial.matchXMaterial("ORANGE_STAINED_GLASS_PANE").map(XMaterial::parseItem).orElse(null);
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

        List<Transaction> transactions = data.getTransactionHistory();
        int slot = 9;
        for (int i = 0; i < transactions.size() && slot < 45; i++) {
            Transaction tx = transactions.get(i);
            final Transaction currentTx = tx;
            final int currentSlot = slot;

            addButton(currentSlot, new InventoryButton()
                .creator(p -> {
                    String matName = currentTx.getType() == TransactionType.BUY ? "LIME_DYE" : "RED_DYE";
                    ItemStack item = XMaterial.matchXMaterial(matName).map(XMaterial::parseItem).orElse(null);
                    if (item != null) {
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            String typeColor = currentTx.getType() == TransactionType.BUY ? "&a" : "&c";
                            meta.setDisplayName(plugin.getMessageManager().colorize(typeColor + "&l" + currentTx.getType().name() + " &7- " + currentTx.getAssetId()));
                            String pnlColor = currentTx.getProfitLoss() >= 0 ? "&a+" : "&c";
                            meta.setLore(Arrays.asList(
                                plugin.getMessageManager().colorize("&7Date: &e" + DATE_FORMAT.format(new Date(currentTx.getTimestamp()))),
                                plugin.getMessageManager().colorize("&7Amount: &e" + String.format("%.4f", currentTx.getAmount())),
                                plugin.getMessageManager().colorize("&7Price: &e$" + String.format("%.2f", currentTx.getPrice())),
                                plugin.getMessageManager().colorize("&7Total: &e$" + String.format("%.2f", currentTx.getTotalCost())),
                                plugin.getMessageManager().colorize("&7PnL: " + pnlColor + "$" + String.format("%.2f", Math.abs(currentTx.getProfitLoss())))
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