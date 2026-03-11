package me.iyan.nindyapi.hologram;

import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.hologram.Hologram;
import lombok.Getter;
import me.iyan.Broker;
import org.bukkit.Location;
import org.bukkit.Color;
import org.bukkit.entity.Display;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class HologramManager {
    
    private final Broker plugin;
    private final Map<String, Hologram> managedHolograms;
    private boolean fancyHologramsEnabled;
    
    public HologramManager(Broker plugin) {
        this.plugin = plugin;
        this.managedHolograms = new HashMap<>();
        this.fancyHologramsEnabled = FancyHologramsPlugin.isEnabled();
        
        if (fancyHologramsEnabled) {
            plugin.getLogger().info("Hooked into FancyHolograms");
        } else {
            plugin.getLogger().warning("FancyHolograms not found! Hologram features disabled.");
        }
    }
    
    public Hologram createOrUpdateHologram(String name, Location location, List<String> lines) {
        if (!fancyHologramsEnabled) return null;
        
        try {
            de.oliver.fancyholograms.api.HologramManager manager = FancyHologramsPlugin.get().getHologramManager();
            
            Hologram existing = managedHolograms.get(name);
            if (existing != null) {
                if (existing.getData() instanceof TextHologramData textData) {
                    textData.setText(lines);
                    textData.setLocation(location);
                    existing.forceUpdate();
                    return existing;
                } else {
                    manager.removeHologram(existing);
                    managedHolograms.remove(name);
                }
            }
            
            TextHologramData data = new TextHologramData(name, location);
            data.setText(lines);
            data.setBillboard(Display.Billboard.CENTER);
            data.setBackground(Color.fromARGB(0x80000000));
            data.setPersistent(false);
            
            Hologram hologram = manager.create(data);
            manager.addHologram(hologram);
            managedHolograms.put(name, hologram);
            
            return hologram;
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to create/update hologram: " + name);
            e.printStackTrace();
            return null;
        }
    }
    
    public void removeHologram(String name) {
        if (!fancyHologramsEnabled) return;
        
        try {
            Hologram hologram = managedHolograms.remove(name);
            if (hologram != null) {
                FancyHologramsPlugin.get().getHologramManager().removeHologram(hologram);
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to remove hologram: " + name);
            e.printStackTrace();
        }
    }
    
    public void removeAllHolograms() {
        if (!fancyHologramsEnabled) return;
        
        managedHolograms.keySet().forEach(this::removeHologram);
        managedHolograms.clear();
    }
    
    public boolean isEnabled() {
        return fancyHologramsEnabled;
    }
}