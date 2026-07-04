package com.stocktips.ui;

import com.stocktips.engine.Prediction;
import com.stocktips.engine.PredictionEngine;
import com.stocktips.engine.MarketDataFetcher;
import com.stocktips.db.PredictionTracker;
import com.stocktips.db.TrackedPrediction;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import yahoofinance.Stock;
import yahoofinance.histquotes.HistoricalQuote;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class PrimaryController {

    @FXML private TabPane mainTabPane;

    // Dashboard Tab
    @FXML private Label statusLabel;
    @FXML private TableView<Prediction> predictionsTable;
    @FXML private TableColumn<Prediction, String> colSymbol;
    @FXML private TableColumn<Prediction, Double> colPrice;
    @FXML private TableColumn<Prediction, Double> colTarget;
    @FXML private TableColumn<Prediction, Double> colRsi;
    @FXML private TableColumn<Prediction, String> colReasoning;

    // Graph Tab
    @FXML private TextField graphSymbolField;
    @FXML private LineChart<String, Number> stockLineChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    // Tracker Tab
    @FXML private TableView<TrackedPrediction> trackerTable;
    @FXML private TableColumn<TrackedPrediction, String> trkColDate;
    @FXML private TableColumn<TrackedPrediction, String> trkColSymbol;
    @FXML private TableColumn<TrackedPrediction, Double> trkColPredictedPrice;
    @FXML private TableColumn<TrackedPrediction, Double> trkColCurrentPrice;
    @FXML private TableColumn<TrackedPrediction, Double> trkColReturn;
    @FXML private TableColumn<TrackedPrediction, String> trkColStatus;

    @FXML
    public void initialize() {
        // Setup Dashboard columns
        colSymbol.setCellValueFactory(new PropertyValueFactory<>("symbol"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("currentPrice"));
        colTarget.setCellValueFactory(new PropertyValueFactory<>("targetPrice"));
        colRsi.setCellValueFactory(new PropertyValueFactory<>("rsi"));
        colReasoning.setCellValueFactory(new PropertyValueFactory<>("reasoning"));

        // Setup Tracker columns
        trkColDate.setCellValueFactory(new PropertyValueFactory<>("predictionDate"));
        trkColSymbol.setCellValueFactory(new PropertyValueFactory<>("symbol"));
        trkColPredictedPrice.setCellValueFactory(new PropertyValueFactory<>("entryPrice"));
        trkColCurrentPrice.setCellValueFactory(new PropertyValueFactory<>("currentPrice"));
        trkColReturn.setCellValueFactory(new PropertyValueFactory<>("returnPercentage"));
        trkColStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        trackerTable.setRowFactory(tv -> new TableRow<TrackedPrediction>() {
            @Override
            protected void updateItem(TrackedPrediction item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else {
                    if ("SUCCESS".equals(item.getStatus())) {
                        setStyle("-fx-background-color: #c8e6c9;"); // Light green
                    } else if ("FAILED".equals(item.getStatus())) {
                        setStyle("-fx-background-color: #ffcdd2;"); // Light red
                    } else {
                        setStyle("");
                    }
                }
            }
        });

        statusLabel.setText("Ready to run analysis on market.");
    }

    @FXML
    private void handleRunAnalysis() {
        statusLabel.setText("Running Analysis... please wait.");
        predictionsTable.getItems().clear();
        
        CompletableFuture.supplyAsync(() -> {
            List<Prediction> results = PredictionEngine.runAnalysis();
            PredictionTracker.savePredictions(results);
            return results;
        }).thenAccept(results -> Platform.runLater(() -> {
            predictionsTable.getItems().addAll(results);
            statusLabel.setText("Analysis complete. Found " + results.size() + " BUY signals.");
        })).exceptionally(ex -> {
            Platform.runLater(() -> statusLabel.setText("Error: " + ex.getMessage()));
            return null;
        });
    }

    @FXML
    private void handleLoadGraph() {
        String symbol = graphSymbolField.getText().trim().toUpperCase();
        if (symbol.isEmpty()) return;
        
        stockLineChart.getData().clear();
        
        CompletableFuture.supplyAsync(() -> {
            return MarketDataFetcher.fetchStockData(symbol);
        }).thenAccept(stock -> Platform.runLater(() -> {
            if (stock == null) return;
            try {
                List<HistoricalQuote> history = stock.getHistory();
                if (history == null || history.isEmpty()) return;
                
                if (history.get(0).getDate().after(history.get(history.size()-1).getDate())) {
                    Collections.reverse(history);
                }
                
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName(symbol + " (5 Years)");
                
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MMM-yy");
                
                for (HistoricalQuote hq : history) {
                    if (hq.getClose() != null) {
                        String dateStr = hq.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate().format(dtf);
                        series.getData().add(new XYChart.Data<>(dateStr, hq.getClose().doubleValue()));
                    }
                }
                
                stockLineChart.getData().add(series);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }));
    }

    @FXML
    private void handleRefreshTracker() {
        trackerTable.getItems().clear();
        
        CompletableFuture.supplyAsync(() -> {
            return PredictionTracker.evaluatePredictions();
        }).thenAccept(results -> Platform.runLater(() -> {
            trackerTable.getItems().addAll(results);
        }));
    }
}
