package com.nindy.broker.market;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Asset {
    
    private final String id;
    private String displayName;
    private double price;
    private double basePrice;
    private double minPrice;
    private double maxPrice;
    private double volatility;
    private double totalBuyVolume;
    private double totalSellVolume;
    private final List<Double> priceHistory;
    
    public Asset(String id, String displayName, double basePrice, double minPrice, double maxPrice, double volatility) {
        this.id = id;
        this.displayName = displayName;
        this.price = basePrice;
        this.basePrice = basePrice;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.volatility = volatility;
        this.totalBuyVolume = 0;
        this.totalSellVolume = 0;
        this.priceHistory = new ArrayList<>();
        this.priceHistory.add(basePrice);
    }
    
    public void recordBuy(double amount) {
        totalBuyVolume += amount;
        recalculatePrice();
    }
    
    public void recordSell(double amount) {
        totalSellVolume += amount;
        recalculatePrice();
    }
    
    private void recalculatePrice() {
        double netDemand = totalBuyVolume - totalSellVolume;
        double totalVolume = totalBuyVolume + totalSellVolume;
        if (totalVolume == 0) return;
        
        double demandRatio = netDemand / totalVolume;
        double priceChange = basePrice * volatility * demandRatio;
        double newPrice = basePrice + priceChange;
        
        this.price = Math.max(minPrice, Math.min(maxPrice, newPrice));
        
        priceHistory.add(this.price);
        if (priceHistory.size() > 100) {
            priceHistory.remove(0);
        }
    }
    
    public void applyRandomFluctuation(double factor) {
        double change = price * volatility * factor;
        double newPrice = price + change;
        this.price = Math.max(minPrice, Math.min(maxPrice, newPrice));
        priceHistory.add(this.price);
        if (priceHistory.size() > 100) {
            priceHistory.remove(0);
        }
    }
    
    public double getPriceChange() {
        if (priceHistory.size() < 2) return 0;
        double previous = priceHistory.get(priceHistory.size() - 2);
        return price - previous;
    }
    
    public double getPriceChangePercent() {
        if (priceHistory.size() < 2) return 0;
        double previous = priceHistory.get(priceHistory.size() - 2);
        if (previous == 0) return 0;
        return ((price - previous) / previous) * 100;
    }
}