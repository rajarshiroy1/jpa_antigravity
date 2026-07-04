package com.jyotish;

import com.jyotish.db.CityDatabase;
import com.jyotish.engine.AstroEngine;
import com.jyotish.engine.DasaCalculations;
import com.jyotish.engine.ShadbalaCalculations;
import com.jyotish.engine.VedicCharts;
import com.jyotish.ui.VedicChartCanvas;
import com.jyotish.engine.PredictionsEngine;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class PrimaryController {

    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> hourCombo;
    @FXML private ComboBox<String> minCombo;
    @FXML private ComboBox<String> secCombo;
    @FXML private ComboBox<CityDatabase.City> cityCombo;
    @FXML private TextField latField;
    @FXML private TextField lonField;
    @FXML private TextField tzField;
    @FXML private ComboBox<String> ayanCombo;
    @FXML private ComboBox<String> styleCombo;

    @FXML private StackPane d1Pane;
    @FXML private StackPane d9Pane;
    @FXML private StackPane d10Pane;
    @FXML private StackPane d60Pane;

    @FXML private TableView<AstroEngine.PlanetData> positionsTable;
    @FXML private TableColumn<AstroEngine.PlanetData, String> colPlanet;
    @FXML private TableColumn<AstroEngine.PlanetData, String> colLongitude;
    @FXML private TableColumn<AstroEngine.PlanetData, String> colSign;
    @FXML private TableColumn<AstroEngine.PlanetData, String> colNakshatra;
    @FXML private TableColumn<AstroEngine.PlanetData, String> colPada;
    @FXML private TableColumn<AstroEngine.PlanetData, String> colRuler;

    @FXML private TreeView<String> vimshottariTree;
    @FXML private TreeView<String> ashtottariTree;

    @FXML private TableView<ShadbalaCalculations.PlanetStrength> strengthsTable;
    @FXML private TableColumn<ShadbalaCalculations.PlanetStrength, String> colStrPlanet;
    @FXML private TableColumn<ShadbalaCalculations.PlanetStrength, String> colSthana;
    @FXML private TableColumn<ShadbalaCalculations.PlanetStrength, String> colDig;
    @FXML private TableColumn<ShadbalaCalculations.PlanetStrength, String> colNaisargika;
    @FXML private TableColumn<ShadbalaCalculations.PlanetStrength, String> colKala;
    @FXML private TableColumn<ShadbalaCalculations.PlanetStrength, String> colTotal;
    @FXML private TableColumn<ShadbalaCalculations.PlanetStrength, String> colVargaPoints;

    @FXML private DatePicker predDatePicker;
    @FXML private Label activeDasaLabel;
    @FXML private Label mdPredictionLabel;
    @FXML private Label adPredictionLabel;
    @FXML private Label strengthCommentaryLabel;

    private List<DasaCalculations.DasaPeriod> computedMahadasas;
    private Map<String, ShadbalaCalculations.PlanetStrength> computedStrengths;
    private AstroEngine.PlanetData[] computedPlanetData;

    @FXML
    public void initialize() {
        // Set default date to today
        datePicker.setValue(LocalDate.now());
        predDatePicker.setValue(LocalDate.now());

        // Populate time selection boxes
        for (int i = 0; i < 24; i++) {
            hourCombo.getItems().add(String.format("%02d", i));
        }
        for (int i = 0; i < 60; i++) {
            minCombo.getItems().add(String.format("%02d", i));
            secCombo.getItems().add(String.format("%02d", i));
        }
        hourCombo.setValue("12");
        minCombo.setValue("00");
        secCombo.setValue("00");

        // Populate Ayanamsha and Chart Styles
        ayanCombo.setItems(FXCollections.observableArrayList("Lahiri", "KP"));
        ayanCombo.setValue("Lahiri");

        styleCombo.setItems(FXCollections.observableArrayList("South Indian", "North Indian"));
        styleCombo.setValue("South Indian");

        // Populate City Selector
        cityCombo.setItems(FXCollections.observableArrayList(CityDatabase.getAllCities()));
        cityCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                latField.setText(String.format("%.4f", newVal.getLatitude()));
                lonField.setText(String.format("%.4f", newVal.getLongitude()));
                tzField.setText(String.format("%.1f", newVal.getTimezoneOffset()));
            }
        });

        // Setup Positions Table Columns (using lambdas to bypass module-info reflection restrictions)
        colPlanet.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(data.getValue().name) : null);
        colLongitude.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(formatDms(data.getValue().degreeInSign)) : null);
        colSign.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(AstroEngine.ZODIAC_SIGNS[data.getValue().signIndex]) : null);
        colNakshatra.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(AstroEngine.NAKSHATRAS[data.getValue().nakshatraIndex]) : null);
        colPada.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(String.valueOf(data.getValue().pada)) : null);
        colRuler.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(data.getValue().nakshatraRuler) : null);

        // Setup Strengths Table Columns
        colStrPlanet.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(data.getValue().getPlanetName()) : null);
        colSthana.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(String.format("%.3f", data.getValue().getSthanaBala())) : null);
        colDig.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(String.format("%.3f", data.getValue().getDigBala())) : null);
        colNaisargika.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(String.format("%.3f", data.getValue().getNaisargikaBala())) : null);
        colKala.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(String.format("%.3f", data.getValue().getKalaBala())) : null);
        colTotal.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(String.format("%.3f", data.getValue().getTotalShadbala())) : null);
        colVargaPoints.setCellValueFactory(data -> data.getValue() != null ? new SimpleStringProperty(String.format("%d / 4", data.getValue().getVargaStrengthsCount())) : null);

        // Automatically trigger calculation with default city (New Delhi)
        for (CityDatabase.City city : cityCombo.getItems()) {
            if (city.getName().contains("New Delhi")) {
                cityCombo.getSelectionModel().select(city);
                break;
            }
        }
        handleCalculate();
    }

    @FXML
    private void handleCalculate() {
        LocalDate date = datePicker.getValue();
        if (date == null) return;

        // Ensure text fields are not empty to prevent NumberFormatException/NullPointerException
        if (latField.getText() == null || latField.getText().trim().isEmpty() ||
            lonField.getText() == null || lonField.getText().trim().isEmpty() ||
            tzField.getText() == null || tzField.getText().trim().isEmpty()) {
            return;
        }

        int hour = Integer.parseInt(hourCombo.getValue());
        int min = Integer.parseInt(minCombo.getValue());
        double sec = Double.parseDouble(secCombo.getValue());

        double lat = Double.parseDouble(latField.getText());
        double lon = Double.parseDouble(lonField.getText());
        double tz = Double.parseDouble(tzField.getText());

        String ayanamsha = ayanCombo.getValue();
        boolean isNorthIndian = "North Indian".equalsIgnoreCase(styleCombo.getValue());

        // Perform astronomical calculations
        AstroEngine.PlanetData[] pd = AstroEngine.calculateHoroscope(
                date.getYear(), date.getMonthValue(), date.getDayOfMonth(),
                hour, min, sec, lon, lat, tz, ayanamsha);

        // Compute divisional charts
        VedicCharts.ChartData d1 = VedicCharts.calculateChart(VedicCharts.ChartType.D1, pd);
        VedicCharts.ChartData d9 = VedicCharts.calculateChart(VedicCharts.ChartType.D9, pd);
        VedicCharts.ChartData d10 = VedicCharts.calculateChart(VedicCharts.ChartType.D10, pd);
        VedicCharts.ChartData d60 = VedicCharts.calculateChart(VedicCharts.ChartType.D60, pd);

        // Update Charts UI Canvas
        updateCanvas(d1Pane, d1, isNorthIndian);
        updateCanvas(d9Pane, d9, isNorthIndian);
        updateCanvas(d10Pane, d10, isNorthIndian);
        updateCanvas(d60Pane, d60, isNorthIndian);

        // Populate Table View
        positionsTable.getItems().clear();
        for (int i = 0; i < pd.length; i++) {
            positionsTable.getItems().add(pd[i]);
        }

        // Calculate Vimshottari Dasas (based on Moon's longitude - index 1)
        double moonLon = pd[1].siderealLongitude;
        List<DasaCalculations.DasaPeriod> vimshottari = DasaCalculations.calculateVimshottari(moonLon, date);
        populateDasaTree(vimshottariTree, vimshottari, "Vimshottari Dasa Tree");

        // Calculate Ashtottari Dasas
        List<DasaCalculations.DasaPeriod> ashtottari = DasaCalculations.calculateAshtottari(moonLon, date);
        populateDasaTree(ashtottariTree, ashtottari, "Ashtottari Dasa Tree");

        // Calculate Strengths (Shadbala & Vargas)
        Map<String, ShadbalaCalculations.PlanetStrength> strengths = 
                ShadbalaCalculations.calculateStrengths(pd, d1, d9, d10, d60);
        
        strengthsTable.getItems().clear();
        for (String planet : AstroEngine.PLANETS) {
            if (strengths.containsKey(planet)) {
                strengthsTable.getItems().add(strengths.get(planet));
            }
        }

        // Cache states for predictions tab
        this.computedMahadasas = vimshottari;
        this.computedStrengths = strengths;
        this.computedPlanetData = pd;

        // Automatically calculate Dasa predictions
        handleShowPredictions();
    }

    private void updateCanvas(StackPane pane, VedicCharts.ChartData chart, boolean isNorthIndian) {
        pane.getChildren().clear();
        // Instantiate custom chart drawing canvas
        VedicChartCanvas canvas = new VedicChartCanvas(250, 250);
        pane.getChildren().add(canvas);
        
        canvas.setChartData(chart);
        canvas.setNorthIndianStyle(isNorthIndian);
    }

    private void populateDasaTree(TreeView<String> treeView, List<DasaCalculations.DasaPeriod> dasas, String rootName) {
        TreeItem<String> root = new TreeItem<>(rootName);
        root.setExpanded(true);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

        for (DasaCalculations.DasaPeriod md : dasas) {
            String labelMD = String.format("%s Mahadasa (%s to %s)", 
                    md.getLord(), md.getStartDate().format(dtf), md.getEndDate().format(dtf));
            TreeItem<String> mdNode = new TreeItem<>(labelMD);

            // Add Antar Dasas
            for (DasaCalculations.DasaPeriod ad : md.getAntardasas()) {
                String labelAD = String.format("  └─ %s Antardasa (%s to %s)", 
                        ad.getLord(), ad.getStartDate().format(dtf), ad.getEndDate().format(dtf));
                mdNode.getChildren().add(new TreeItem<>(labelAD));
            }
            root.getChildren().add(mdNode);
        }

        treeView.setRoot(root);
    }

    private String formatDms(double deg) {
        int d = (int) deg;
        double min = (deg - d) * 60.0;
        int m = (int) min;
        int s = (int) Math.round((min - m) * 60.0);
        if (s >= 60) {
            s = 0;
            m += 1;
        }
        if (m >= 60) {
            m = 0;
            d += 1;
        }
        return String.format("%02d° %02d' %02d\"", d, m, s);
    }

    @FXML
    private void handleShowPredictions() {
        if (computedMahadasas == null || predDatePicker.getValue() == null) {
            activeDasaLabel.setText("Please calculate a horoscope first.");
            mdPredictionLabel.setText("-");
            adPredictionLabel.setText("-");
            strengthCommentaryLabel.setText("-");
            return;
        }

        LocalDate targetDate = predDatePicker.getValue();
        DasaCalculations.DasaPeriod[] active = PredictionsEngine.getActiveDasaPeriod(computedMahadasas, targetDate);

        if (active == null || active[0] == null) {
            activeDasaLabel.setText("No active Dasa found for target date: " + targetDate);
            mdPredictionLabel.setText("-");
            adPredictionLabel.setText("-");
            strengthCommentaryLabel.setText("-");
            return;
        }

        DasaCalculations.DasaPeriod md = active[0];
        DasaCalculations.DasaPeriod ad = active[1];

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
        String dasaText = String.format("Active Dasa: %s (ends %s) ➔ Bhukti: %s (ends %s)",
                md.getLord(), md.getEndDate().format(dtf),
                (ad != null ? ad.getLord() : "None"),
                (ad != null ? ad.getEndDate().format(dtf) : "-"));

        activeDasaLabel.setText(dasaText);

        // 1. Set Mahadasa prediction
        mdPredictionLabel.setText(PredictionsEngine.getMahadasaPrediction(md.getLord()));

        // 2. Set Antardasa prediction
        if (ad != null) {
            adPredictionLabel.setText(PredictionsEngine.getAntardasaPrediction(md.getLord(), ad.getLord()));
        } else {
            adPredictionLabel.setText("No active Antardasa in this period.");
        }

        // 3. Build dynamic strength commentary
        StringBuilder sb = new StringBuilder();
        if (computedStrengths != null && computedPlanetData != null) {
            // Mahadasa Lord strength
            ShadbalaCalculations.PlanetStrength mdStr = computedStrengths.get(md.getLord());
            AstroEngine.PlanetData mdPd = null;
            for (AstroEngine.PlanetData pd : computedPlanetData) {
                if (pd.name.equalsIgnoreCase(md.getLord())) {
                    mdPd = pd;
                    break;
                }
            }
            if (mdStr != null && mdPd != null) {
                sb.append(PredictionsEngine.getStrengthCommentary(md.getLord(), mdStr, mdPd));
            }

            // Antardasa Lord strength
            if (ad != null && !ad.getLord().equalsIgnoreCase(md.getLord())) {
                ShadbalaCalculations.PlanetStrength adStr = computedStrengths.get(ad.getLord());
                AstroEngine.PlanetData adPd = null;
                for (AstroEngine.PlanetData pd : computedPlanetData) {
                    if (pd.name.equalsIgnoreCase(ad.getLord())) {
                        adPd = pd;
                        break;
                    }
                }
                if (adStr != null && adPd != null) {
                    sb.append("\n\n").append(PredictionsEngine.getStrengthCommentary(ad.getLord(), adStr, adPd));
                }
            }
        }

        if (sb.length() == 0) {
            strengthCommentaryLabel.setText("No strength details available.");
        } else {
            strengthCommentaryLabel.setText(sb.toString());
        }
    }
}
