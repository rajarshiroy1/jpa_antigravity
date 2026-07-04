package com.jyotish.engine;

import java.util.HashMap;
import java.util.Map;

public class ShadbalaCalculations {

    public static class PlanetStrength {
        private final String planetName;
        private final double sthanaBala; // Positional Strength in Rupas
        private final double digBala;    // Directional Strength in Rupas
        private final double naisargikaBala; // Natural Strength in Rupas
        private final double kalaBala;   // Temporal Strength in Rupas
        private final double totalShadbala; // Total in Rupas
        private final int vargaStrengthsCount; // Number of charts out of D1, D9, D10, D60 in benefic/own/exaltation signs

        public PlanetStrength(String planetName, double sthanaBala, double digBala, 
                              double naisargikaBala, double kalaBala, int vargaStrengthsCount) {
            this.planetName = planetName;
            this.sthanaBala = sthanaBala;
            this.digBala = digBala;
            this.naisargikaBala = naisargikaBala;
            this.kalaBala = kalaBala;
            this.totalShadbala = sthanaBala + digBala + naisargikaBala + kalaBala;
            this.vargaStrengthsCount = vargaStrengthsCount;
        }

        public String getPlanetName() { return planetName; }
        public double getSthanaBala() { return sthanaBala; }
        public double getDigBala() { return digBala; }
        public double getNaisargikaBala() { return naisargikaBala; }
        public double getKalaBala() { return kalaBala; }
        public double getTotalShadbala() { return totalShadbala; }
        public int getVargaStrengthsCount() { return vargaStrengthsCount; }
    }

    // Exaltation longitudes of the 7 traditional planets (in degrees)
    private static final Map<String, Double> EXALTATION_POINTS = new HashMap<>();
    static {
        EXALTATION_POINTS.put("Sun", 10.0);       // Aries
        EXALTATION_POINTS.put("Moon", 33.0);      // Taurus
        EXALTATION_POINTS.put("Mars", 298.0);     // Capricorn
        EXALTATION_POINTS.put("Mercury", 165.0);  // Virgo
        EXALTATION_POINTS.put("Jupiter", 95.0);   // Cancer
        EXALTATION_POINTS.put("Venus", 357.0);    // Pisces
        EXALTATION_POINTS.put("Saturn", 200.0);   // Libra
    }

    // Natural strengths (Naisargika Bala) in Rupas
    private static final Map<String, Double> NAISARGIKA_BALAS = new HashMap<>();
    static {
        NAISARGIKA_BALAS.put("Sun", 1.0);
        NAISARGIKA_BALAS.put("Moon", 0.857);
        NAISARGIKA_BALAS.put("Venus", 0.714);
        NAISARGIKA_BALAS.put("Jupiter", 0.571);
        NAISARGIKA_BALAS.put("Mercury", 0.429);
        NAISARGIKA_BALAS.put("Mars", 0.286);
        NAISARGIKA_BALAS.put("Saturn", 0.143);
    }

    // Sign rulers mapping
    private static final int[] SIGN_RULERS = {
        4, 5, 3, 1, 0, 3, 5, 4, 6, 7, 7, 6 // Aries (Mars=4) to Pisces (Jupiter=6)
        // 0=Sun, 1=Moon, 2=Mars(but in PLANETS array Mars is index 2, Mercury is 3, Jupiter is 4, Venus is 5, Saturn is 6)
        // Let's verify indexing in PLANETS: Sun(0), Moon(1), Mars(2), Mercury(3), Jupiter(4), Venus(5), Saturn(6)
        // So sign rulers index mapping:
        // Aries: Mars (2), Taurus: Venus (5), Gemini: Mercury (3), Cancer: Moon (1), Leo: Sun (0), Virgo: Mercury (3)
        // Libra: Venus (5), Scorpio: Mars (2), Sagittarius: Jupiter (4), Capricorn: Saturn (6), Aquarius: Saturn (6), Pisces: Jupiter (4)
    };
    
    private static final int[] ACTUAL_SIGN_RULERS = {
        2, 5, 3, 1, 0, 3, 5, 2, 4, 6, 6, 4
    };

    public static Map<String, PlanetStrength> calculateStrengths(AstroEngine.PlanetData[] planetData, 
                                                                  VedicCharts.ChartData d1, 
                                                                  VedicCharts.ChartData d9, 
                                                                  VedicCharts.ChartData d10, 
                                                                  VedicCharts.ChartData d60) {
        
        Map<String, PlanetStrength> strengths = new HashMap<>();

        // Get Lagna sign and Sun house to determine Day/Night birth
        int lagnaSign = d1.getLagnaSignIndex();
        int sunSign = d1.getSignOfPlanet("Su");
        int sunHouse = (sunSign - lagnaSign + 12) % 12 + 1;
        boolean isDayBirth = (sunHouse >= 7 && sunHouse <= 12); // Sun is above horizon (7th to 12th house)

        // Moon Nakshatra fraction to determine waxing/waning for Paksha Bala
        double moonLon = planetData[1].siderealLongitude;
        double sunLon = planetData[0].siderealLongitude;
        double diff = (moonLon - sunLon + 360.0) % 360.0;
        boolean isWaxing = (diff >= 0 && diff < 180.0); // Shukla Paksha (waxing)

        // Iterate through the 7 planets
        for (int i = 0; i < 7; i++) {
            String name = AstroEngine.PLANETS[i];
            AstroEngine.PlanetData pd = planetData[i];

            // 1. Sthana Bala (Positional Strength)
            // A. Uchcha Bala: exaltation strength
            double exaltLon = EXALTATION_POINTS.get(name);
            double debLon = (exaltLon + 180.0) % 360.0;
            double distToDeb = Math.abs(pd.siderealLongitude - debLon);
            if (distToDeb > 180.0) {
                distToDeb = 360.0 - distToDeb;
            }
            double sthanaBala = distToDeb / 180.0 * 1.5; // Up to 1.5 Rupas (90 Virupas)

            // 2. Dig Bala (Directional Strength)
            double digBala = 0.0;
            double lagnaLon = planetData[9].siderealLongitude;
            
            // House cusps positions
            double house1Cusp = lagnaLon;
            double house4Cusp = (lagnaLon + 90.0) % 360.0;
            double house7Cusp = (lagnaLon + 180.0) % 360.0;
            double house10Cusp = (lagnaLon + 270.0) % 360.0;

            double targetCusp = 0.0;
            if (name.equals("Jupiter") || name.equals("Mercury")) {
                targetCusp = house1Cusp; // Max in 1st house
            } else if (name.equals("Moon") || name.equals("Venus")) {
                targetCusp = house4Cusp; // Max in 4th house
            } else if (name.equals("Saturn")) {
                targetCusp = house7Cusp; // Max in 7th house
            } else if (name.equals("Sun") || name.equals("Mars")) {
                targetCusp = house10Cusp; // Max in 10th house
            }

            double distToOpp = Math.abs(pd.siderealLongitude - ((targetCusp + 180.0) % 360.0));
            if (distToOpp > 180.0) {
                distToOpp = 360.0 - distToOpp;
            }
            digBala = distToOpp / 180.0 * 1.0; // Up to 1.0 Rupa (60 Virupas)

            // 3. Naisargika Bala (Natural Strength)
            double naisargikaBala = NAISARGIKA_BALAS.get(name);

            // 4. Kala Bala (Temporal Strength)
            double kalaBala = 0.2; // Base temporal strength
            
            // A. Diva-Ratri Bala
            if (name.equals("Sun") || name.equals("Jupiter") || name.equals("Venus")) {
                if (isDayBirth) kalaBala += 1.0; // Diurnal planets get strength in day birth
            } else if (name.equals("Moon") || name.equals("Mars") || name.equals("Saturn")) {
                if (!isDayBirth) kalaBala += 1.0; // Nocturnal planets get strength in night birth
            } else {
                // Mercury is strong both day and night
                kalaBala += 1.0;
            }

            // B. Paksha Bala
            if (name.equals("Jupiter") || name.equals("Venus")) {
                kalaBala += 0.5; // Benefics are naturally strong
            } else if (name.equals("Moon")) {
                if (isWaxing) {
                    kalaBala += 0.8;
                } else {
                    kalaBala += 0.2;
                }
            } else if (name.equals("Mercury")) {
                // Mercury behaves as benefic
                kalaBala += 0.4;
            } else {
                // Malefics (Sun, Mars, Saturn) are strong in dark fortnight
                if (!isWaxing) {
                    kalaBala += 0.4;
                }
            }

            // 5. Varga Strengths (out of D1, D9, D10, D60)
            int vargaCount = 0;
            VedicCharts.ChartData[] charts = {d1, d9, d10, d60};
            for (VedicCharts.ChartData chart : charts) {
                int signIdx = chart.getSignOfPlanet(getAbbreviation(name));
                int rulerIdx = ACTUAL_SIGN_RULERS[signIdx];
                if (rulerIdx == i) {
                    vargaCount++; // Planet is in its own sign
                } else if (isExaltationSign(name, signIdx)) {
                    vargaCount += 2; // Planet is in its exaltation sign
                }
            }

            strengths.put(name, new PlanetStrength(name, sthanaBala, digBala, naisargikaBala, kalaBala, vargaCount));
        }

        return strengths;
    }

    private static boolean isExaltationSign(String planetName, int signIndex) {
        switch (planetName) {
            case "Sun": return signIndex == 0;      // Aries
            case "Moon": return signIndex == 1;     // Taurus
            case "Mars": return signIndex == 9;     // Capricorn
            case "Mercury": return signIndex == 5;  // Virgo
            case "Jupiter": return signIndex == 3;  // Cancer
            case "Venus": return signIndex == 11;   // Pisces
            case "Saturn": return signIndex == 6;    // Libra
            default: return false;
        }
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
}
