package com.stocktips.engine;

import org.ta4j.core.BarSeries;
import org.ta4j.core.BaseBarSeries;
import org.ta4j.core.indicators.RSIIndicator;
import org.ta4j.core.indicators.SMAIndicator;
import org.ta4j.core.indicators.helpers.ClosePriceIndicator;
import yahoofinance.Stock;
import yahoofinance.histquotes.HistoricalQuote;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;

public class TechnicalAnalyzer {

    public static class AnalysisResult {
        public double currentPrice;
        public double rsi;
        public double sma50;
        public double sma200;
        public boolean isGoldenCross;
        public boolean isOversold;
    }

    public static AnalysisResult analyze(Stock stock) {
        if (stock == null) return null;
        try {
            List<HistoricalQuote> history = stock.getHistory();
            if (history == null || history.isEmpty()) return null;

            // YahooFinance returns history from newest to oldest by default usually, so we might need to reverse it.
            // Let's ensure it's oldest to newest for ta4j
            if (history.get(0).getDate().after(history.get(history.size()-1).getDate())) {
                Collections.reverse(history);
            }

            BarSeries series = new BaseBarSeries(stock.getSymbol() + "_bars");
            for (HistoricalQuote quote : history) {
                if (quote.getClose() == null) continue;
                ZonedDateTime date = ZonedDateTime.ofInstant(quote.getDate().toInstant(), ZoneId.systemDefault());
                // ta4j expects unique times, sometimes Yahoo has duplicates for same day if not careful
                try {
                    series.addBar(date, quote.getOpen().doubleValue(), quote.getHigh().doubleValue(),
                            quote.getLow().doubleValue(), quote.getClose().doubleValue(), quote.getVolume());
                } catch (IllegalArgumentException e) {
                    // Ignore duplicate date bars
                }
            }

            if (series.getBarCount() < 200) {
                return null; // Not enough data for SMA200
            }

            ClosePriceIndicator closePrice = new ClosePriceIndicator(series);
            RSIIndicator rsiIndicator = new RSIIndicator(closePrice, 14);
            SMAIndicator sma50 = new SMAIndicator(closePrice, 50);
            SMAIndicator sma200 = new SMAIndicator(closePrice, 200);

            int lastIndex = series.getEndIndex();
            
            AnalysisResult result = new AnalysisResult();
            result.currentPrice = closePrice.getValue(lastIndex).doubleValue();
            result.rsi = rsiIndicator.getValue(lastIndex).doubleValue();
            result.sma50 = sma50.getValue(lastIndex).doubleValue();
            result.sma200 = sma200.getValue(lastIndex).doubleValue();
            
            result.isOversold = result.rsi < 35;
            // Golden cross: 50 SMA > 200 SMA (uptrend signal)
            result.isGoldenCross = result.sma50 > result.sma200;
            
            return result;
        } catch (Exception e) {
            System.err.println("Failed technical analysis for " + stock.getSymbol() + ": " + e.getMessage());
            return null;
        }
    }
}
