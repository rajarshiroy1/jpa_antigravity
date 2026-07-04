package com.jyotish.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VedicCharts {

    public enum ChartType {
        D1("Rashi (D1)"),
        D9("Navamsha (D9)"),
        D10("Dashamsha (D10)"),
        D60("Shastiamsha (D60)");

        private final String displayName;
        ChartType(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    public static class ChartData {
        private final ChartType type;
        private final int lagnaSignIndex;
        private final Map<Integer, List<String>> signToPlanetsMap = new HashMap<>();
        private final Map<String, Integer> planetToSignMap = new HashMap<>();

        public ChartData(ChartType type, int lagnaSignIndex) {
            this.type = type;
            this.lagnaSignIndex = lagnaSignIndex;
            for (int i = 0; i < 12; i++) {
                signToPlanetsMap.put(i, new ArrayList<>());
            }
        }

        public ChartType getType() { return type; }
        public int getLagnaSignIndex() { return lagnaSignIndex; }

        public void addPlanet(String name, int signIndex) {
            signToPlanetsMap.get(signIndex).add(name);
            planetToSignMap.put(name, signIndex);
        }

        public List<String> getPlanetsInSign(int signIndex) {
            return signToPlanetsMap.get(signIndex);
        }

        public int getSignOfPlanet(String name) {
            return planetToSignMap.getOrDefault(name, 0);
        }

        public int getHouseOfPlanet(String name) {
            int sign = getSignOfPlanet(name);
            return (sign - lagnaSignIndex + 12) % 12 + 1;
        }

        public int getHouseOfSign(int signIndex) {
            return (signIndex - lagnaSignIndex + 12) % 12 + 1;
        }
    }

    public static ChartData calculateChart(ChartType type, AstroEngine.PlanetData[] planetDataList) {
        // Lagna is index 9 in planetDataList
        AstroEngine.PlanetData lagna = planetDataList[9];
        int lagnaSign = calculateVargaSign(type, lagna.siderealLongitude);
        ChartData chart = new ChartData(type, lagnaSign);

        // Add 9 planets (excluding Lagna itself, but we can register Lagna as a symbol in the chart map too)
        chart.addPlanet("Asc", lagnaSign);
        
        // Add Sun, Moon, Mars, etc. (indices 0 to 8)
        for (int i = 0; i < 9; i++) {
            AstroEngine.PlanetData pd = planetDataList[i];
            int pSign = calculateVargaSign(type, pd.siderealLongitude);
            chart.addPlanet(getAbbreviation(pd.name), pSign);
        }

        return chart;
    }

    private static String getAbbreviation(String fullName) {
        switch (fullName) {
            case "Sun": return "Su";
            case "Moon": return "Mo";
            case "Mars": return "Ma";
            case "Mercury": return "Me";
            case "Jupiter": return "Ju";
            case "Venus": return "Ve";
            case "Saturn": return "Sa";
            case "Rahu": return "Ra";
            case "Ketu": return "Ke";
            case "Lagna": return "Asc";
            default: return fullName;
        }
    }

    public static int calculateVargaSign(ChartType type, double siderealLongitude) {
        int rashiSign = (int) (siderealLongitude / 30.0);
        double degreesInSign = siderealLongitude % 30.0;

        switch (type) {
            case D1:
                return rashiSign;

            case D9: // Navamsha
                int navamshaPart = (int) (degreesInSign / 3.33333333); // 3° 20' each
                int startSignD9;
                if (rashiSign % 4 == 0) { // Fire signs (Aries, Leo, Sagittarius) -> starts from Aries (0)
                    startSignD9 = 0;
                } else if (rashiSign % 4 == 1) { // Earth signs (Taurus, Virgo, Capricorn) -> starts from Capricorn (9)
                    startSignD9 = 9;
                } else if (rashiSign % 4 == 2) { // Air signs (Gemini, Libra, Aquarius) -> starts from Libra (6)
                    startSignD9 = 6;
                } else { // Water signs (Cancer, Scorpio, Pisces) -> starts from Cancer (3)
                    startSignD9 = 3;
                }
                return (startSignD9 + navamshaPart) % 12;

            case D10: // Dashamsha
                int dashamshaPart = (int) (degreesInSign / 3.0); // 3° each
                int startSignD10;
                if (rashiSign % 2 == 0) { // Odd signs -> starts from the sign itself
                    startSignD10 = rashiSign;
                } else { // Even signs -> starts from the 9th sign from itself
                    startSignD10 = (rashiSign + 8) % 12;
                }
                return (startSignD10 + dashamshaPart) % 12;

            case D60: // Shastiamsha
                int shastiamshaPart = (int) (degreesInSign / 0.5); // 30' (0.5°) each
                int startSignD60;
                if (rashiSign % 2 == 0) { // Odd signs -> starts from the sign itself
                    startSignD60 = rashiSign;
                } else { // Even signs -> starts from the 12th sign from itself
                    startSignD60 = (rashiSign + 11) % 12;
                }
                return (startSignD60 + shastiamshaPart) % 12;

            default:
                return rashiSign;
        }
    }
}
