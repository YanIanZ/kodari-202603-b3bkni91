package me.iyan.map;

import me.iyan.Broker;
import me.iyan.data.PriceHistory;
import me.iyan.market.Asset;
import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapPalette;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;

import java.awt.*;
import java.util.List;

public class ChartMapRenderer extends MapRenderer {

    private final Broker plugin;
    private final String assetId;
    private boolean dirty;

    public ChartMapRenderer(Broker plugin, String assetId) {
        super(false);
        this.plugin = plugin;
        this.assetId = assetId;
        this.dirty = true;
    }

    public void markDirty() {
        this.dirty = true;
    }

    @Override
    public void render(MapView view, MapCanvas canvas, Player player) {
        if (!dirty) return;
        dirty = false;

        Asset asset = plugin.getTradingManager().getAsset(assetId);
        if (asset == null) {
            drawBackground(canvas);
            drawCenteredText(canvas, "Asset not found", 64, MapPalette.matchColor(255, 80, 80));
            return;
        }

        drawBackground(canvas);
        drawGrid(canvas);

        List<PriceHistory> history = asset.getPriceHistory();
        if (history.size() < 2) {
            drawCenteredText(canvas, "Not enough data", 64, MapPalette.matchColor(150, 150, 150));
            return;
        }

        int displayCount = Math.min(history.size(), 100);
        int from = history.size() - displayCount;
        List<PriceHistory> slice = history.subList(from, history.size());

        double minPrice = slice.stream().mapToDouble(PriceHistory::getPrice).min().orElse(0);
        double maxPrice = slice.stream().mapToDouble(PriceHistory::getPrice).max().orElse(1);
        if (maxPrice == minPrice) maxPrice = minPrice + 1;

        int padLeft = 10;
        int padRight = 4;
        int padTop = 12;
        int padBottom = 14;
        int chartW = 128 - padLeft - padRight;
        int chartH = 128 - padTop - padBottom;

        byte priceColor = asset.isPriceUp()
            ? MapPalette.matchColor(63, 185, 80)
            : MapPalette.matchColor(248, 81, 73);

        int prevX = -1, prevY = -1;
        for (int i = 0; i < slice.size(); i++) {
            double price = slice.get(i).getPrice();
            int x = padLeft + (int) ((double) i / (slice.size() - 1) * chartW);
            int y = padTop + chartH - (int) ((price - minPrice) / (maxPrice - minPrice) * chartH);

            if (prevX >= 0) {
                drawLine(canvas, prevX, prevY, x, y, priceColor);
            }
            prevX = x;
            prevY = y;
        }

        String symbol = asset.getSymbol();
        String priceStr = "$" + String.format("%.2f", asset.getPrice());
        String changeStr = String.format("%.2f", asset.getPriceChange()) + "%";
        byte white = MapPalette.matchColor(230, 237, 243);
        byte gray = MapPalette.matchColor(139, 148, 158);

        drawText(canvas, symbol, 1, 2, white);
        drawText(canvas, priceStr, 1, 119, white);
        drawText(canvas, changeStr, 80, 119, priceColor);
        drawText(canvas, String.format("%.0f", minPrice), 1, padTop + chartH - 2, gray);
        drawText(canvas, String.format("%.0f", maxPrice), 1, padTop, gray);
    }

    private void drawBackground(MapCanvas canvas) {
        byte bg = MapPalette.matchColor(13, 17, 23);
        for (int x = 0; x < 128; x++) {
            for (int y = 0; y < 128; y++) {
                canvas.setPixel(x, y, bg);
            }
        }
    }

    private void drawGrid(MapCanvas canvas) {
        byte gridColor = MapPalette.matchColor(33, 38, 45);
        for (int y = 12; y < 114; y += 25) {
            for (int x = 10; x < 124; x++) {
                canvas.setPixel(x, y, gridColor);
            }
        }
        for (int x = 10; x < 124; x += 28) {
            for (int y = 12; y < 114; y++) {
                canvas.setPixel(x, y, gridColor);
            }
        }
    }

    private void drawLine(MapCanvas canvas, int x1, int y1, int x2, int y2, byte color) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;
        while (true) {
            if (x1 >= 0 && x1 < 128 && y1 >= 0 && y1 < 128) {
                canvas.setPixel(x1, y1, color);
            }
            if (x1 == x2 && y1 == y2) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x1 += sx; }
            if (e2 < dx) { err += dx; y1 += sy; }
        }
    }

    private void drawText(MapCanvas canvas, String text, int x, int y, byte color) {
        canvas.drawText(x, y, org.bukkit.map.MinecraftFont.Font, text.length() > 20 ? text.substring(0, 20) : text);
    }

    private void drawCenteredText(MapCanvas canvas, String text, int y, byte ignored) {
        int width = text.length() * 6;
        canvas.drawText(Math.max(0, (128 - width) / 2), y, org.bukkit.map.MinecraftFont.Font, text);
    }
}