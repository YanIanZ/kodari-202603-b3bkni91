package me.iyan.market;

import lombok.Getter;
import me.iyan.Broker;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.scheduler.BukkitTask;

import java.util.Random;

@Getter
public class MarketScheduler {

    private final Broker plugin;
    private BukkitTask task;
    private final Random random;
    private boolean wasOpen;

    public MarketScheduler(Broker plugin) {
        this.plugin = plugin;
        this.random = new Random();
        this.wasOpen = false;
    }

    public void start() {
        if (task != null) {
            task.cancel();
        }

        FileConfiguration config = plugin.getFileManager().getConfig("setting.yml");
        long interval = config != null ? config.getLong("market.update-interval", 60) * 20L : 1200L;

        task = plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, this::updatePrices, interval, interval);
    }

    private void updatePrices() {
        boolean isOpen = plugin.getTradingManager().isMarketOpen();

        if (!wasOpen && isOpen) {
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                FileConfiguration cfg = plugin.getFileManager().getConfig("setting.yml");
                String msg = cfg != null ? cfg.getString("market.opening-message", "&aMarket is now OPEN!") : "&aMarket is now OPEN!";
                plugin.getServer().broadcastMessage(plugin.getMessageManager().colorize(msg));
            });
        } else if (wasOpen && !isOpen) {
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                FileConfiguration cfg = plugin.getFileManager().getConfig("setting.yml");
                String msg = cfg != null ? cfg.getString("market.closing-message", "&cMarket is now CLOSED!") : "&cMarket is now CLOSED!";
                plugin.getServer().broadcastMessage(plugin.getMessageManager().colorize(msg));
            });
        }

        wasOpen = isOpen;

        if (!isOpen) return;

        FileConfiguration config = plugin.getFileManager().getConfig("setting.yml");
        double baseVolatility = config != null ? config.getDouble("price-calculation.base-volatility", 0.02) : 0.02;
        double volumeImpact = config != null ? config.getDouble("price-calculation.volume-impact", 0.0001) : 0.0001;
        double maxChange = config != null ? config.getDouble("price-calculation.max-change-per-tick", 0.05) : 0.05;

        for (Asset asset : plugin.getTradingManager().getAllAssets()) {
            asset.setPreviousPrice(asset.getPrice());

            double volatility = baseVolatility;
            double netVolume = asset.getBuyVolume() - asset.getSellVolume();
            double volumeEffect = netVolume * volumeImpact;

            double change = (random.nextGaussian() * volatility) + volumeEffect;
            change = Math.max(-maxChange, Math.min(maxChange, change));

            double newPrice = asset.getPrice() * (1 + change);
            newPrice = Math.max(asset.getBasePrice() * 0.1, newPrice);

            asset.setPrice(newPrice);
            asset.recordPrice();

            asset.setBuyVolume(asset.getBuyVolume() * 0.9);
            asset.setSellVolume(asset.getSellVolume() * 0.9);
        }

        plugin.getSecurityManager().clearOldTransactionRecords();
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }


}