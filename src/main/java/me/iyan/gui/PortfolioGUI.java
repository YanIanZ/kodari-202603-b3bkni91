package me.iyan.gui;

import com.cryptomorin.xseries.XMaterial;
import me.iyan.Broker;
import me.iyan.data.PlayerData;
import me.iyan.data.Position;
import me.iyan.market.Asset;
import me.iyan.market.TradeResult;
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

public class PortfolioGUI extends InventoryGUI {

    private final Broker plugin;
    private final Player viewer;

    public PortfolioGUI(Broker plugin, Player viewer) {
        this.plugin = plugin;
        this.viewer = viewer;
    }

    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, 54, plugin.getMessageManager().colorize("&0&lMy Portfolio"));
    }

    @Override
    public void decorate(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());

        ItemStack border = XMaterial.matchXMaterial("PURPLE_STAINED_GLASS_PANE").map(XMaterial::parseItem).orElse(null);
        if (border != null) {
            ItemMeta bm = border.getItemMeta();
            if (bm != null) {
                bm.setDisplayName(" ");
                border.setItemMeta(bm);
            }
        }
        int[] borderSlots = {0,1,2,3,5,6,7,8,45,46,47,50,51,52,53};
        for (int slot : borderSlots) {
            if (border != null) getInventory().setItem(slot, border.clone());
        }

        double totalInvested = 0;
        double currentValue = 0;
        double totalPnL = 0;
        for (Position pos : data.getPositions()) {
            Asset asset = plugin.getTradingManager().getAsset(pos.getAssetId());
            if (asset != null) {
                totalInvested += pos.getAmount() * pos.getEntryPrice();
                currentValue += pos.calculateValue(asset.getPrice());
                totalPnL += pos.calculateProfit(asset.getPrice());
            }
        }

        final double fInvested = totalInvested;
        final double fValue = currentValue;
        final double fPnL = totalPnL;

        addButton(4, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("WRITABLE_BOOK").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        String pnlColor = fPnL >= 0 ? "&a+" : "&c";
                        meta.setDisplayName(plugin.getMessageManager().colorize("&e&lPortfolio Summary"));
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7Total Positions: &e" + data.getPositions().size()),
                            plugin.getMessageManager().colorize("&7Total Invested: &e$" + String.format("%.2f", fInvested)),
                            plugin.getMessageManager().colorize("&7Current Value: &e$" + String.format("%.2f", fValue)),
                            plugin.getMessageManager().colorize("&7PnL: " + pnlColor + "$" + String.format("%.2f", Math.abs(fPnL))),
                            "",
                            plugin.getMessageManager().colorize("&7Balance: &e$" + String.format("%.2f", data.getBalance())),
                            plugin.getMessageManager().colorize("&7Net Profit: &e$" + String.format("%.2f", data.getNetProfit()))
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {})
        );

        int slot = 9;
        List<Position> positions = new ArrayList<>(data.getPositions());
        for (int i = 0; i < positions.size() && slot < 45; i++) {
            Position pos = positions.get(i);
            Asset asset = plugin.getTradingManager().getAsset(pos.getAssetId());
            if (asset == null) continue;

            final Position currentPos = pos;
            final Asset currentAsset = asset;
            final int currentSlot = slot;

            addButton(currentSlot, new InventoryButton()
                .creator(p -> {
                    ItemStack item = XMaterial.matchXMaterial(currentAsset.getIcon()).map(XMaterial::parseItem).orElse(
                        XMaterial.matchXMaterial("PAPER").map(XMaterial::parseItem).orElse(null)
                    );
                    if (item != null) {
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            double profit = currentPos.calculateProfit(currentAsset.getPrice());
                            double profitPct = currentPos.calculateProfitPercentage(currentAsset.getPrice());
                            String profitColor = profit >= 0 ? "&a+" : "&c";

                            meta.setDisplayName(plugin.getMessageManager().colorize(currentAsset.getDisplayName() + " &7(" + currentPos.getType().name() + ")"));
                            meta.setLore(Arrays.asList(
                                plugin.getMessageManager().colorize("&7Units: &e" + String.format("%.4f", currentPos.getAmount())),
                                plugin.getMessageManager().colorize("&7Entry: &e$" + String.format("%.2f", currentPos.getEntryPrice())),
                                plugin.getMessageManager().colorize("&7Current: &e$" + String.format("%.2f", currentAsset.getPrice())),
                                plugin.getMessageManager().colorize("&7PnL: " + profitColor + "$" + String.format("%.2f", Math.abs(profit)) + " (" + String.format("%.2f", profitPct) + "%)"),
                                "",
                                plugin.getMessageManager().colorize("&eClick to close position")
                            ));
                            item.setItemMeta(meta);
                        }
                    }
                    return item;
                })
                .consumer(event -> {
                    Player clicker = (Player) event.getWhoClicked();
                    plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                        TradeResult result = plugin.getTradingManager().closePosition(clicker.getUniqueId(), currentPos);
                        plugin.getServer().getScheduler().runTask(plugin, () -> {
                            if (result.isSuccess()) {
                                String profitMsg = result.getProfitLoss() >= 0
                                    ? "&a+$" + String.format("%.2f", result.getProfitLoss())
                                    : "&c-$" + String.format("%.2f", Math.abs(result.getProfitLoss()));
                                clicker.sendMessage(plugin.getMessageManager().colorize("&aPosition closed! PnL: " + profitMsg));
                                PortfolioGUI newGui = new PortfolioGUI(plugin, clicker);
                                plugin.getGuiManager().openGUI(newGui, clicker);
                            } else {
                                clicker.sendMessage(plugin.getMessageManager().colorize("&c" + result.getMessage()));
                            }
                        });
                    });
                })
            );
            slot++;
        }

        addButton(48, new InventoryButton()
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

        addButton(49, new InventoryButton()
            .creator(p -> {
                ItemStack item = XMaterial.matchXMaterial("BARRIER").map(XMaterial::parseItem).orElse(null);
                if (item != null) {
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(plugin.getMessageManager().colorize("&c&lClose All Positions"));
                        meta.setLore(Arrays.asList(
                            plugin.getMessageManager().colorize("&7Close all open positions"),
                            plugin.getMessageManager().colorize("&7at current market prices."),
                            "",
                            plugin.getMessageManager().colorize("&cThis action cannot be undone!"),
                            "",
                            plugin.getMessageManager().colorize("&eClick to close all")
                        ));
                        item.setItemMeta(meta);
                    }
                }
                return item;
            })
            .consumer(event -> {
                Player clicker = (Player) event.getWhoClicked();
                PlayerData pd = plugin.getDataManager().getPlayerData(clicker.getUniqueId());
                List<Position> allPos = new ArrayList<>(pd.getPositions());
                plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                    double totalProfitLoss = 0;
                    for (Position p : allPos) {
                        TradeResult r = plugin.getTradingManager().closePosition(clicker.getUniqueId(), p);
                        if (r.isSuccess()) {
                            totalProfitLoss += r.getProfitLoss();
                        }
                    }
                    final double finalPnL = totalProfitLoss;
                    plugin.getServer().getScheduler().runTask(plugin, () -> {
                        String pnlMsg = finalPnL >= 0
                            ? "&a+$" + String.format("%.2f", finalPnL)
                            : "&c-$" + String.format("%.2f", Math.abs(finalPnL));
                        clicker.sendMessage(plugin.getMessageManager().colorize("&aAll positions closed! Total PnL: " + pnlMsg));
                        PortfolioGUI newGui = new PortfolioGUI(plugin, clicker);
                        plugin.getGuiManager().openGUI(newGui, clicker);
                    });
                });
            })
        );

        super.decorate(player);
    }
}