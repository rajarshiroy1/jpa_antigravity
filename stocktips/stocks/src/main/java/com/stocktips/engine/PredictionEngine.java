package com.stocktips.engine;

import yahoofinance.Stock;
import yahoofinance.quotes.stock.StockStats;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PredictionEngine {
    
    // Using a subset of popular large-cap tech/blue-chip stocks to avoid API rate limits
    public static final String[] UNIVERSE = {
        "AAPL", "MSFT", "GOOGL", "AMZN", "META", "TSLA", "NVDA", "JPM", "JNJ", "V",
        "PG", "UNH", "HD", "MA", "DIS", "PYPL", "BAC", "VZ", "ADBE", "CMCSA",
        "NFLX", "INTC", "PFE", "KO", "PEP", "T", "XOM", "CSCO", "ABT", "MRK",
        "RELIANCE.NS", "TCS.NS", "HDFCBANK.NS", "INFY.NS", "ICICIBANK.NS"
    };

    public static List<Prediction> runAnalysis() {
        List<Prediction> predictions = new ArrayList<>();

        for (String symbol : UNIVERSE) {
            Stock stock = MarketDataFetcher.fetchStockData(symbol);
            if (stock == null) continue;

            TechnicalAnalyzer.AnalysisResult ta = TechnicalAnalyzer.analyze(stock);
            if (ta == null) continue;

            StockStats stats = stock.getStats();
            double pe = stats != null && stats.getPe() != null ? stats.getPe().doubleValue() : -1;
            
            int score = 0;
            StringBuilder reason = new StringBuilder();
            
            if (ta.isOversold) {
                score += 50;
                reason.append("RSI Oversold (").append(String.format("%.1f", ta.rsi)).append("). ");
            } else if (ta.rsi < 50) {
                score += 20;
                reason.append("RSI Neutral-Low (").append(String.format("%.1f", ta.rsi)).append("). ");
            } else {
                score -= 20;
                reason.append("RSI High (").append(String.format("%.1f", ta.rsi)).append("). ");
            }
            
            if (ta.isGoldenCross) {
                score += 30;
                reason.append("Uptrend (50 SMA > 200 SMA). ");
            } else {
                reason.append("Downtrend (50 SMA < 200 SMA). ");
            }
            
            if (pe > 0 && pe < 25) {
                score += 20;
                reason.append("Good Value P/E: ").append(String.format("%.1f", pe)).append(". ");
            } else if (pe >= 25) {
                score -= 10;
                reason.append("High Val P/E: ").append(String.format("%.1f", pe)).append(". ");
            }
            
            // If the score is decent, we consider it a BUY
            if (score >= 30) {
                // Set a simple 10% target
                double target = ta.currentPrice * 1.10;
                predictions.add(new Prediction(symbol, ta.currentPrice, target, ta.rsi, reason.toString()));
            }
        }
        
        // Sort by RSI ascending (most oversold first)
        predictions.sort(Comparator.comparingDouble(Prediction::getRsi));
        
        // Return top 20
        return predictions.size() > 20 ? predictions.subList(0, 20) : predictions;
    }
}
