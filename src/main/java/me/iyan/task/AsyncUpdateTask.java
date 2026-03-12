package me.iyan.task;

import me.iyan.Broker;
import org.bukkit.scheduler.BukkitTask;

public class AsyncUpdateTask {

    private final Broker plugin;
    private BukkitTask task;

    public AsyncUpdateTask(Broker plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (task != null) task.cancel();
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            plugin.getGuiManager().refreshAllGUIs();
        }, 200L, 200L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }
}