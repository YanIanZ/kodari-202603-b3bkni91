package me.iyan.map;

import lombok.Getter;
import me.iyan.Broker;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapView;

import java.util.HashMap;
import java.util.Map;

@Getter
public class MapChartManager {

    private final Broker plugin;
    private final Map<String, ChartMapRenderer> renderers;

    public MapChartManager(Broker plugin) {
        this.plugin = plugin;
        this.renderers = new HashMap<>();
    }

    public ItemStack createChartMap(Player player, String assetId) {
        if (plugin.getTradingManager().getAsset(assetId) == null) return null;

        MapView mapView = Bukkit.createMap(player.getWorld());
        mapView.getRenderers().clear();
        mapView.setTrackingPosition(false);
        mapView.setUnlimitedTracking(false);
        mapView.setScale(MapView.Scale.CLOSEST);

        ChartMapRenderer renderer = new ChartMapRenderer(plugin, assetId);
        mapView.addRenderer(renderer);
        renderers.put(assetId, renderer);

        ItemStack map = new ItemStack(Material.FILLED_MAP);
        MapMeta meta = (MapMeta) map.getItemMeta();
        if (meta != null) {
            meta.setMapView(mapView);
            meta.setDisplayName(plugin.getMessageManager().colorize("&#58A6FF📊 " + assetId.toUpperCase() + " Price Chart"));
            map.setItemMeta(meta);
        }
        return map;
    }

    public void invalidateAll() {
        renderers.values().forEach(ChartMapRenderer::markDirty);
    }

    public void invalidate(String assetId) {
        ChartMapRenderer renderer = renderers.get(assetId);
        if (renderer != null) renderer.markDirty();
    }
}