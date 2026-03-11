package com.nindy.broker.data;

import lombok.Data;

@Data
public class PriceHistory {
    
    private final double price;
    private final long timestamp;
    
    public PriceHistory(double price, long timestamp) {
        this.price = price;
        this.timestamp = timestamp;
    }
}