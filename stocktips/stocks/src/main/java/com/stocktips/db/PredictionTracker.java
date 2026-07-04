package com.stocktips.db;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.stocktips.engine.Prediction;
import yahoofinance.Stock;
import yahoofinance.YahooFinance;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PredictionTracker {

    private static final String FILE_PATH = "predictions.json";
    private static final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    public static void savePredictions(List<Prediction> predictions) {
        List<TrackedPrediction> tracked = loadPredictions();
        LocalDate today = LocalDate.now();

        for (Prediction p : predictions) {
            // Avoid adding duplicates for the same day
            boolean exists = tracked.stream().anyMatch(t -> t.getSymbol().equals(p.getSymbol()) && t.getPredictionDate().equals(today));
            if (!exists) {
                tracked.add(new TrackedPrediction(today, p.getSymbol(), p.getCurrentPrice(), p.getCurrentPrice(), 0.0, "PENDING"));
            }
        }

        try {
            mapper.writeValue(new File(FILE_PATH), tracked);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<TrackedPrediction> loadPredictions() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try {
            return mapper.readValue(file, new TypeReference<List<TrackedPrediction>>() {});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static List<TrackedPrediction> evaluatePredictions() {
        List<TrackedPrediction> tracked = loadPredictions();
        boolean updated = false;

        for (TrackedPrediction tp : tracked) {
            try {
                Stock stock = YahooFinance.get(tp.getSymbol());
                if (stock != null && stock.getQuote() != null && stock.getQuote().getPrice() != null) {
                    double currentPrice = stock.getQuote().getPrice().doubleValue();
                    tp.setCurrentPrice(currentPrice);
                    
                    double returnPct = ((currentPrice - tp.getEntryPrice()) / tp.getEntryPrice()) * 100.0;
                    tp.setReturnPercentage(returnPct);
                    
                    if (returnPct >= 5.0) {
                        tp.setStatus("SUCCESS");
                    } else if (returnPct <= -5.0) {
                        tp.setStatus("FAILED");
                    } else {
                        tp.setStatus("PENDING");
                    }
                    updated = true;
                }
            } catch (Exception e) {
                System.err.println("Failed to fetch update for " + tp.getSymbol());
            }
        }
        
        if (updated) {
            try {
                mapper.writeValue(new File(FILE_PATH), tracked);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        return tracked;
    }
}
