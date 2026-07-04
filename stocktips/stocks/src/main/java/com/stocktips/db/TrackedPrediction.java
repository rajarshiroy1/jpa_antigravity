package com.stocktips.db;

import java.time.LocalDate;

public class TrackedPrediction {
    private LocalDate predictionDate;
    private String symbol;
    private double entryPrice;
    private double currentPrice;
    private double returnPercentage;
    private String status;

    public TrackedPrediction() {} // for Jackson

    public TrackedPrediction(LocalDate predictionDate, String symbol, double entryPrice, double currentPrice, double returnPercentage, String status) {
        this.predictionDate = predictionDate;
        this.symbol = symbol;
        this.entryPrice = entryPrice;
        this.currentPrice = currentPrice;
        this.returnPercentage = returnPercentage;
        this.status = status;
    }

    public LocalDate getPredictionDate() { return predictionDate; }
    public void setPredictionDate(LocalDate predictionDate) { this.predictionDate = predictionDate; }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public double getEntryPrice() { return entryPrice; }
    public void setEntryPrice(double entryPrice) { this.entryPrice = entryPrice; }

    public double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }

    public double getReturnPercentage() { return returnPercentage; }
    public void setReturnPercentage(double returnPercentage) { this.returnPercentage = returnPercentage; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
