package me.iyan.listener;

import me.iyan.Broker;
import me.iyan.gui.TradingGUI;
import me.iyan.nindyapi.hologram.HologramManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class HologramInteractListener implements Listener {

    private final Broker plugin;

    public HologramInteractListener(Broker plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        Entity entity = event.getRightClicked();
        if (entity.getType() != EntityType.INTERACTION) return;

        String uuid = entity.getUniqueId().toString();
        HologramManager.HologramData data = plugin.getHologramManager().getByInteractionUUID(uuid);
        if (data == null) return;

        event.setCancelled(true);
        Player player = event.getPlayer();

        if (!player.hasPermission("broker.use")) {
            player.sendMessage(plugin.getMessageManager().colorize("&#FF4444You don't have permission to trade!"));
            return;
        }

        switch (data.getType()) {
            case ASSET_PRICE -> {
                if (data.getAssetId() == null) return;
                if (!plugin.getSecurityManager().canOpenGUI(player.getUniqueId())) {
                    player.sendMessage(plugin.getMessageManager().colorize("&#FF4444Please wait before opening the menu again!"));
                    return;
                }
                plugin.getSecurityManager().recordGUIOpen(player.getUniqueId());
                TradingGUI gui = new TradingGUI(plugin, player, data.getAssetId());
                plugin.getGuiManager().openGUI(gui, player);
            }
            case LEADERBOARD_TRADERS, LEADERBOARD_PROFIT -> {
                plugin.getGuiManager().openGUI(player, "leaderboard");
            }
            case MARKET_OVERVIEW -> {
                plugin.getGuiManager().openGUI(player, "market");
            }
            default -> {
                plugin.getGuiManager().openGUI(player, "mainmenu");
            }
        }
    }
}