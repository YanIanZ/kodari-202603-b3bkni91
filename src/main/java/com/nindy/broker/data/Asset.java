package com.nindy.broker.data;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Asset {
    
    private final String id;
    private final String name;
    private final String displayName;
    private double price;
    private final double basePrice;
    private final double volatility;
    private double buyVolume;
    private double sellVolume;
    private final List<PriceHistory> priceHistory;
    
    public Asset(String id, String name, String displayName, double basePrice, double volatility) {
        this.id = id;
        this.name = name;
        this.displayName = displayName;
        this.price = basePrice;
        this.basePrice = basePrice;
        this.volatility = volatility;
        this.buyVolume = 0.0;
        this.sellVolume = 0.0;
        this.priceHistory = new ArrayList<>();
        addPriceHistory(basePrice);
    }
    
    public void updatePrice(double newPrice) {
        this.price = newPrice;
        addPriceHistory(newPrice);
    }
    
    public void addBuyVolume(double amount) {
        this.buyVolume += amount;
    }
    
    public void addSellVolume(double amount) {
        this.sellVolume += amount;
    }
    
    public void resetVolumes() {
        this.buyVolume = 0.0;
        this.sellVolume = 0.0;
    }
    
    private void addPriceHistory(double price) {
        priceHistory.add(new PriceHistory(price, System.currentTimeMillis()));
        if (priceHistory.size() > 100) {
            priceHistory.remove(0);
        }
    }
    
    public double getPriceChange() {
        if (priceHistory.size() < 2) return 0.0;
        double oldPrice = priceHistory.get(priceHistory.size() - 2).getPrice();
        return ((price - oldPrice) / oldPrice) * 100;
    }
}