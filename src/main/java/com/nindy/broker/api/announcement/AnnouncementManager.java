package com.nindy.broker.api.announcement;

import com.nindy.broker.Broker;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

public class AnnouncementManager {
    
    private final Broker plugin;
    private BukkitTask task;
    private int index;
    
    public AnnouncementManager(Broker plugin) {
        this.plugin = plugin;
        this.index = 0;
    }
    
    public void startAnnouncements() {
        if (task != null) {
            task.cancel();
        }
        
        long interval = 20L * 300;
        
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            List<String> announcements = plugin.getFileManager().getConfig("setting.yml") != null
                ? plugin.getFileManager().getConfig("setting.yml").getStringList("announcements")
                : null;
            
            if (announcements == null || announcements.isEmpty()) return;
            
            if (index >= announcements.size()) index = 0;
            
            String message = plugin.getMessageManager().colorize(announcements.get(index));
            plugin.getServer().broadcastMessage(message);
            index++;
        }, interval, interval);
    }
    
    public void stopAnnouncements() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }
}