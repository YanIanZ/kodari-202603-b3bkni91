package me.iyan.market;

import lombok.Getter;

@Getter
public class TradeResult {

    private final boolean success;
    private final String message;
    private final double profitLoss;

    public TradeResult(boolean success, String message, double profitLoss) {
        this.success = success;
        this.message = message;
        this.profitLoss = profitLoss;
    }

    public static TradeResult success(String message, double profitLoss) {
        return new TradeResult(true, message, profitLoss);
    }

    public static TradeResult fail(String message) {
        return new TradeResult(false, message, 0);
    }
}