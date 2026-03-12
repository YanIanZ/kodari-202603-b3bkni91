package me.iyan.nindyapi.hologram;

import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.iyan.Broker;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Display;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HologramInternalManager {

    private final Broker plugin;
    private final Map<String, Hologram> managedHolograms;

    public HologramInternalManager(Broker plugin) {
        this.plugin = plugin;
        this.managedHolograms = new HashMap<>();
    }

    public void createOrUpdate(String name, Location location, List<String> lines) {
        try {
            de.oliver.fancyholograms.api.HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
            Hologram existing = managedHolograms.get(name);

            if (existing != null) {
                if (existing.getData() instanceof TextHologramData textData) {
                    textData.setText(lines);
                    if (location != null) textData.setLocation(location);
                    existing.forceUpdate();
                    return;
                }
                manager.removeHologram(existing);
                managedHolograms.remove(name);
            }

            if (location == null) return;

            TextHologramData data = new TextHologramData(name, location);
            data.setText(lines);
            data.setBillboard(Display.Billboard.CENTER);
            data.setBackground(Color.fromARGB(0x80000000));
            data.setPersistent(false);

            Hologram hologram = manager.create(data);
            manager.addHologram(hologram);
            managedHolograms.put(name, hologram);
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to create/update hologram '" + name + "': " + e.getMessage());
        }
    }

    public void remove(String name) {
        try {
            Hologram hologram = managedHolograms.remove(name);
            if (hologram != null) {
                FancyHologramsPlugin.get().getHologramManager().removeHologram(hologram);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to remove hologram '" + name + "': " + e.getMessage());
        }
    }

    public void removeAll() {
        new HashMap<>(managedHolograms).keySet().forEach(this::remove);
        managedHolograms.clear();
    }
}