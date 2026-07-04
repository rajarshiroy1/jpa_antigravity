package com.stocktips.engine;

public class Prediction {
    private String symbol;
    private double currentPrice;
    private double targetPrice;
    private double rsi;
    private String reasoning;

    public Prediction(String symbol, double currentPrice, double targetPrice, double rsi, String reasoning) {
        this.symbol = symbol;
        this.currentPrice = currentPrice;
        this.targetPrice = targetPrice;
        this.rsi = rsi;
        this.reasoning = reasoning;
    }

    public String getSymbol() { return symbol; }
    public double getCurrentPrice() { return currentPrice; }
    public double getTargetPrice() { return targetPrice; }
    public double getRsi() { return rsi; }
    public String getReasoning() { return reasoning; }
}
