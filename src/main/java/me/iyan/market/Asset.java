package me.iyan.market;

import lombok.Getter;
import lombok.Setter;
import me.iyan.data.PriceHistory;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Asset {

    private final String id;
    private String displayName;
    private String symbol;
    private double basePrice;
    private double price;
    private double previousPrice;
    private String icon;
    private List<String> description;
    private double buyVolume;
    private double sellVolume;
    private final List<PriceHistory> priceHistory;

    public Asset(String id, String displayName, String symbol, double basePrice, String icon, List<String> description) {
        this.id = id;
        this.displayName = displayName;
        this.symbol = symbol;
        this.basePrice = basePrice;
        this.price = basePrice;
        this.previousPrice = basePrice;
        this.icon = icon;
        this.description = description;
        this.buyVolume = 0;
        this.sellVolume = 0;
        this.priceHistory = new ArrayList<>();
        recordPrice();
    }

    public void recordPrice() {
        priceHistory.add(new PriceHistory(price, System.currentTimeMillis()));
        if (priceHistory.size() > 500) {
            priceHistory.remove(0);
        }
    }

    public double getPriceChange() {
        if (previousPrice == 0) return 0;
        return ((price - previousPrice) / previousPrice) * 100;
    }

    public double getPriceChangeFromBase() {
        if (basePrice == 0) return 0;
        return ((price - basePrice) / basePrice) * 100;
    }

    public boolean isPriceUp() {
        return price >= previousPrice;
    }
}