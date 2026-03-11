package com.nindy.broker.market;

import com.nindy.broker.Broker;
import lombok.Getter;
import org.bukkit.scheduler.BukkitTask;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Random;

@Getter
public class MarketScheduler {
    
    private final Broker plugin;
    private BukkitTask priceTask;
    private BukkitTask statusTask;
    private boolean marketOpen;
    private final Random random;
    
    public MarketScheduler(Broker plugin) {
        this.plugin = plugin;
        this.random = new Random();
        this.marketOpen = checkMarketOpen();
    }
    
    public void start() {
        priceTask = plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, this::updatePrices, 20L * 30, 20L * 30);
        statusTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::checkMarketStatus, 20L * 60, 20L * 60);
    }
    
    public void stop() {
        if (priceTask != null) {
            priceTask.cancel();
            priceTask = null;
        }
        if (statusTask != null) {
            statusTask.cancel();
            statusTask = null;
        }
    }
    
    private void updatePrices() {
        if (!marketOpen) return;
        
        for (Asset asset : plugin.getTradingManager().getAllAssets()) {
            double factor = (random.nextDouble() * 2 - 1);
            asset.applyRandomFluctuation(factor);
        }
    }
    
    private void checkMarketStatus() {
        boolean wasOpen = marketOpen;
        marketOpen = checkMarketOpen();
        
        if (!wasOpen && marketOpen) {
            plugin.getServer().broadcastMessage(plugin.getMessageManager().colorize("&a&lMarket is now OPEN! Happy trading!"));
        } else if (wasOpen && !marketOpen) {
            plugin.getServer().broadcastMessage(plugin.getMessageManager().colorize("&c&lMarket is now CLOSED! See you Monday!"));
        }
    }
    
    private boolean checkMarketOpen() {
        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        DayOfWeek day = now.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
    }
    
    public boolean isMarketOpen() {
        return marketOpen;
    }
}