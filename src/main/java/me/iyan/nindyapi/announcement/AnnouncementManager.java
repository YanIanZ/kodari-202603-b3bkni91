package me.iyan.nindyapi.announcement;

import me.iyan.Broker;
import org.bukkit.configuration.file.FileConfiguration;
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
        if (task != null) task.cancel();

        FileConfiguration cfg = plugin.getFileManager().getConfig("setting.yml");
        if (cfg == null || !cfg.getBoolean("announcements.enabled", true)) return;

        long interval = cfg.getLong("announcements.interval", 300) * 20L;

        task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            FileConfiguration config = plugin.getFileManager().getConfig("setting.yml");
            if (config == null) return;

            List<String> messages = config.getStringList("announcements.messages");
            if (messages.isEmpty()) return;

            if (index >= messages.size()) index = 0;
            String message = plugin.getMessageManager().colorize(messages.get(index));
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