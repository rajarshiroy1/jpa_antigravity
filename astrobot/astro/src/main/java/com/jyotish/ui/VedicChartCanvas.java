package com.jyotish.ui;

import com.jyotish.engine.VedicCharts;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class VedicChartCanvas extends Canvas {

    private VedicCharts.ChartData chartData;
    private boolean isNorthIndianStyle = false; // default to South Indian

    public VedicChartCanvas(double width, double height) {
        super(width, height);
        widthProperty().addListener(e -> draw());
        heightProperty().addListener(e -> draw());
    }

    public void setChartData(VedicCharts.ChartData chartData) {
        this.chartData = chartData;
        draw();
    }

    public void setNorthIndianStyle(boolean isNorthIndianStyle) {
        this.isNorthIndianStyle = isNorthIndianStyle;
        draw();
    }

    public void draw() {
        double w = getWidth();
        double h = getHeight();
        GraphicsContext gc = getGraphicsContext2D();

        // Clear canvas
        gc.setFill(Color.web("#121620")); // Dark premium background
        gc.fillRect(0, 0, w, h);

        if (chartData == null) {
            gc.setStroke(Color.web("#d4af37"));
            gc.setLineWidth(1.0);
            gc.strokeRect(0, 0, w, h);
            gc.setFill(Color.web("#a0a5b5"));
            gc.setFont(Font.font("System", FontWeight.NORMAL, 14));
            gc.fillText("No Chart Data Available", w / 2 - 70, h / 2);
            return;
        }

        if (isNorthIndianStyle) {
            drawNorthIndian(gc, w, h);
        } else {
            drawSouthIndian(gc, w, h);
        }
    }

    private void drawSouthIndian(GraphicsContext gc, double w, double h) {
        double cellW = w / 4.0;
        double cellH = h / 4.0;

        gc.setStroke(Color.web("#d4af37")); // Gold borders
        gc.setLineWidth(2.0);

        // Draw outer box
        gc.strokeRect(0, 0, w, h);

        // Draw horizontal grid lines
        gc.strokeLine(0, cellH, w, cellH);
        gc.strokeLine(0, cellH * 3, w, cellH * 3);
        gc.strokeLine(0, cellH * 2, cellW, cellH * 2);
        gc.strokeLine(cellW * 3, cellH * 2, w, cellH * 2);

        // Draw vertical grid lines
        gc.strokeLine(cellW, 0, cellW, h);
        gc.strokeLine(cellW * 3, 0, cellW * 3, h);
        gc.strokeLine(cellW * 2, 0, cellW * 2, cellH);
        gc.strokeLine(cellW * 2, cellH * 3, cellW * 2, h);

        // Draw central label
        gc.setFill(Color.web("#d4af37"));
        gc.setFont(Font.font("System", FontWeight.BOLD, 18));
        gc.fillText(chartData.getType().getDisplayName(), cellW + 15, cellH * 2 - 10);

        // Sign indexes in clockwise border order
        // 0=Aries (col 1, row 0), 1=Taurus (col 2, row 0), 2=Gemini (col 3, row 0), etc.
        int[] rashiIndexToCell = {
            1,  // 0: Aries -> Row 0, Col 1
            2,  // 1: Taurus -> Row 0, Col 2
            3,  // 2: Gemini -> Row 0, Col 3
            7,  // 3: Cancer -> Row 1, Col 3
            11, // 4: Leo -> Row 2, Col 3
            15, // 5: Virgo -> Row 3, Col 3
            14, // 6: Libra -> Row 3, Col 2
            13, // 7: Scorpio -> Row 3, Col 1
            12, // 8: Sagittarius -> Row 3, Col 0
            8,  // 9: Capricorn -> Row 2, Col 0
            4,  // 10: Aquarius -> Row 1, Col 0
            0   // 11: Pisces -> Row 0, Col 0
        };

        String[] shortSignNames = {
            "Mesha", "Vrisha", "Mithu", "Karka", "Simha", "Kanya", 
            "Tula", "Vrish", "Dhanu", "Makar", "Kumbh", "Meena"
        };

        for (int signIdx = 0; signIdx < 12; signIdx++) {
            int cellIdx = rashiIndexToCell[signIdx];
            int row = cellIdx / 4;
            int col = cellIdx % 4;

            double x0 = col * cellW;
            double y0 = row * cellH;

            // Highlight Lagna Sign
            if (signIdx == chartData.getLagnaSignIndex()) {
                gc.setFill(Color.web("#1e2d42")); // subtle highlight
                gc.fillRect(x0 + 2, y0 + 2, cellW - 4, cellH - 4);
                // Draw diagonal slashes for Lagna
                gc.setStroke(Color.web("#00bcd4")); // Cyan Lagna slash
                gc.setLineWidth(1.0);
                gc.strokeLine(x0 + 4, y0 + 4, x0 + 15, y0 + 15);
                gc.strokeLine(x0 + 4, y0 + 15, x0 + 15, y0 + 4);
            }

            // Draw sign name/number
            gc.setFill(Color.web("#808595"));
            gc.setFont(Font.font("System", FontWeight.NORMAL, 10));
            gc.fillText(shortSignNames[signIdx] + " (" + (signIdx + 1) + ")", x0 + 5, y0 + cellH - 6);

            // Draw planets in this sign
            List<String> planets = chartData.getPlanetsInSign(signIdx);
            if (!planets.isEmpty()) {
                gc.setFont(Font.font("System", FontWeight.BOLD, 12));
                gc.setFill(Color.web("#ffffff"));

                double px = x0 + 8;
                double py = y0 + 18;
                int count = 0;
                for (String p : planets) {
                    if (p.equals("Asc")) {
                        gc.setFill(Color.web("#00bcd4")); // Cyan color for Lagna text
                    } else {
                        gc.setFill(Color.web("#ffffff"));
                    }
                    gc.fillText(p, px, py);
                    px += 25;
                    count++;
                    if (count % 3 == 0) {
                        px = x0 + 8;
                        py += 15;
                    }
                }
            }
        }
    }

    private void drawNorthIndian(GraphicsContext gc, double w, double h) {
        gc.setStroke(Color.web("#d4af37")); // Gold borders
        gc.setLineWidth(2.0);

        // Draw outer boundaries
        gc.strokeRect(0, 0, w, h);

        // Draw diagonals
        gc.strokeLine(0, 0, w, h);
        gc.strokeLine(w, 0, 0, h);

        // Draw inner diamond
        gc.strokeLine(w / 2.0, 0, 0, h / 2.0);
        gc.strokeLine(0, h / 2.0, w / 2.0, h);
        gc.strokeLine(w / 2.0, h, w, h / 2.0);
        gc.strokeLine(w, h / 2.0, w / 2.0, 0);

        // Houses mapping in North Indian chart (1 to 12 counter-clockwise starting from top diamond)
        // We will place sign numbers and planet lists at their respective house coordinates.
        double[][] houseCenters = {
            {0.5, 0.32},  // House 1
            {0.33, 0.15}, // House 2
            {0.15, 0.33}, // House 3
            {0.32, 0.5},  // House 4
            {0.15, 0.67}, // House 5
            {0.33, 0.85}, // House 6
            {0.5, 0.68},  // House 7
            {0.67, 0.85}, // House 8
            {0.85, 0.67}, // House 9
            {0.68, 0.5},  // House 10
            {0.85, 0.33}, // House 11
            {0.67, 0.15}  // House 12
        };

        int lagnaSignIdx = chartData.getLagnaSignIndex();

        for (int houseNum = 1; houseNum <= 12; houseNum++) {
            // Compute the sign index residing in this house
            int signIdx = (lagnaSignIdx + (houseNum - 1)) % 12;

            double cx = houseCenters[houseNum - 1][0] * w;
            double cy = houseCenters[houseNum - 1][1] * h;

            // Draw sign number (1-12 where 1 = Aries, 12 = Pisces)
            gc.setFill(Color.web("#808595"));
            gc.setFont(Font.font("System", FontWeight.NORMAL, 10));
            gc.fillText(String.valueOf(signIdx + 1), cx - 4, cy + 12);

            // Fetch planets residing in this sign
            List<String> planets = chartData.getPlanetsInSign(signIdx);
            if (!planets.isEmpty()) {
                gc.setFont(Font.font("System", FontWeight.BOLD, 12));

                double py = cy - 8;
                int count = 0;
                StringBuilder sb = new StringBuilder();
                for (String p : planets) {
                    sb.append(p).append(" ");
                    count++;
                    if (count % 3 == 0 || count == planets.size()) {
                        String text = sb.toString().trim();
                        gc.setFill(text.contains("Asc") ? Color.web("#00bcd4") : Color.web("#ffffff"));
                        gc.fillText(text, cx - (text.length() * 3), py);
                        py += 15;
                        sb.setLength(0);
                    }
                }
            }
        }
    }

    @Override
    public boolean isResizable() {
        return true;
    }

    @Override
    public double prefWidth(double height) {
        return 100;
    }

    @Override
    public double prefHeight(double width) {
        return 100;
    }

    @Override
    public double minWidth(double height) {
        return 50;
    }

    @Override
    public double minHeight(double width) {
        return 50;
    }

    @Override
    public double maxWidth(double height) {
        return Double.MAX_VALUE;
    }

    @Override
    public double maxHeight(double width) {
        return Double.MAX_VALUE;
    }

    @Override
    public void resize(double width, double height) {
        super.setWidth(width);
        super.setHeight(height);
    }
}
