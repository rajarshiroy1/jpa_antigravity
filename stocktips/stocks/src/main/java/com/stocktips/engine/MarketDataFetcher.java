package com.stocktips.engine;

import yahoofinance.Stock;
import yahoofinance.YahooFinance;
import yahoofinance.histquotes.HistoricalQuote;
import yahoofinance.histquotes.Interval;

import java.io.IOException;
import java.util.Calendar;
import java.util.List;

public class MarketDataFetcher {

    /**
     * Fetches up to 5 years of historical data for a given symbol.
     */
    public static Stock fetchStockData(String symbol) {
        try {
            Calendar from = Calendar.getInstance();
            from.add(Calendar.YEAR, -5);
            
            Stock stock = YahooFinance.get(symbol, from, Interval.DAILY);
            return stock;
        } catch (IOException e) {
            System.err.println("Error fetching data for " + symbol + ": " + e.getMessage());
            return null;
        }
    }
}
