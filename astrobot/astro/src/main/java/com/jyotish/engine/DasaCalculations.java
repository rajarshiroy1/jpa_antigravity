package com.jyotish.engine;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DasaCalculations {

    public static class DasaPeriod {
        private final String lord;
        private final LocalDate startDate;
        private final LocalDate endDate;
        private final List<DasaPeriod> antardasas = new ArrayList<>();

        public DasaPeriod(String lord, LocalDate startDate, LocalDate endDate) {
            this.lord = lord;
            this.startDate = startDate;
            this.endDate = endDate;
        }

        public String getLord() { return lord; }
        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
        public List<DasaPeriod> getAntardasas() { return antardasas; }

        @Override
        public String toString() {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
            return String.format("%-10s : %s to %s", lord, startDate.format(dtf), endDate.format(dtf));
        }
    }

    // --- VIMSHOTTARI DASA CONFIGURATION ---
    private static final String[] VIMSHOTTARI_LORDS = {
        "Ketu", "Venus", "Sun", "Moon", "Mars", "Rahu", "Jupiter", "Saturn", "Mercury"
    };
    
    private static final double[] VIMSHOTTARI_YEARS = {
        7.0, 20.0, 6.0, 10.0, 7.0, 18.0, 16.0, 19.0, 17.0
    };

    public static List<DasaPeriod> calculateVimshottari(double moonLon, LocalDate birthDate) {
        // Moon Nakshatra index (0 to 26)
        int nakIndex = (int) (moonLon / 13.33333333);
        double nakStart = nakIndex * 13.33333333;
        double nakPos = moonLon - nakStart;
        double fraction = nakPos / 13.33333333;

        int startingLordIdx = nakIndex % 9;
        double startingYearsTotal = VIMSHOTTARI_YEARS[startingLordIdx];
        double remainingYears = (1.0 - fraction) * startingYearsTotal;

        List<DasaPeriod> mahadasas = new ArrayList<>();
        LocalDate currentDate = birthDate;

        int currentLordIdx = startingLordIdx;
        double currentYears = remainingYears;

        // Generate cycles to cover at least 120 years
        for (int i = 0; i < 9; i++) {
            LocalDate nextDate = currentDate.plusDays((long) (currentYears * 365.25));
            DasaPeriod md = new DasaPeriod(VIMSHOTTARI_LORDS[currentLordIdx], currentDate, nextDate);
            
            // Calculate Antar Dasas
            calculateVimshottariAntardasas(md, currentLordIdx, currentYears / VIMSHOTTARI_YEARS[currentLordIdx]);
            
            mahadasas.add(md);

            currentDate = nextDate;
            currentLordIdx = (currentLordIdx + 1) % 9;
            currentYears = VIMSHOTTARI_YEARS[currentLordIdx];
        }

        return mahadasas;
    }

    private static void calculateVimshottariAntardasas(DasaPeriod parent, int mdLordIdx, double scaleFactor) {
        LocalDate currentStart = parent.getStartDate();
        double mdDurationYears = parent.getEndDate().toEpochDay() - parent.getStartDate().toEpochDay();
        mdDurationYears /= 365.25;

        int adLordIdx = mdLordIdx;
        for (int i = 0; i < 9; i++) {
            double adYears = (VIMSHOTTARI_YEARS[mdLordIdx] * VIMSHOTTARI_YEARS[adLordIdx]) / 120.0;
            // scale factor for the first dasa which is only partially remaining at birth
            double scaledAdYears = adYears * scaleFactor;
            LocalDate currentEnd = currentStart.plusDays((long) (scaledAdYears * 365.25));
            
            // Make sure the last antardasa matches exactly the end date of the mahadasa
            if (i == 8 || currentEnd.isAfter(parent.getEndDate())) {
                currentEnd = parent.getEndDate();
            }

            parent.getAntardasas().add(new DasaPeriod(VIMSHOTTARI_LORDS[adLordIdx], currentStart, currentEnd));
            currentStart = currentEnd;
            adLordIdx = (adLordIdx + 1) % 9;
        }
    }

    // --- ASHTOTTARI DASA CONFIGURATION ---
    private static final String[] ASHTOTTARI_LORDS = {
        "Moon", "Mars", "Mercury", "Saturn", "Jupiter", "Rahu", "Venus", "Sun"
    };

    private static final double[] ASHTOTTARI_YEARS = {
        15.0, 8.0, 17.0, 10.0, 19.0, 12.0, 21.0, 6.0
    };

    public static List<DasaPeriod> calculateAshtottari(double moonLon, LocalDate birthDate) {
        // Map Moon's longitude to the 28-nakshatra scheme (including Abhijit)
        int nak28Idx = get28NakshatraIndex(moonLon);
        double fraction = get28NakshatraFraction(moonLon, nak28Idx);

        int startingLordIdx = getAshtottariLordIndex(nak28Idx);
        double startingYearsTotal = ASHTOTTARI_YEARS[startingLordIdx];
        double remainingYears = (1.0 - fraction) * startingYearsTotal;

        List<DasaPeriod> mahadasas = new ArrayList<>();
        LocalDate currentDate = birthDate;

        int currentLordIdx = startingLordIdx;
        double currentYears = remainingYears;

        // Generate cycles to cover at least 108 years
        for (int i = 0; i < 8; i++) {
            LocalDate nextDate = currentDate.plusDays((long) (currentYears * 365.25));
            DasaPeriod md = new DasaPeriod(ASHTOTTARI_LORDS[currentLordIdx], currentDate, nextDate);

            // Calculate Antar Dasas
            calculateAshtottariAntardasas(md, currentLordIdx, currentYears / ASHTOTTARI_YEARS[currentLordIdx]);
            
            mahadasas.add(md);

            currentDate = nextDate;
            currentLordIdx = (currentLordIdx + 1) % 8;
            currentYears = ASHTOTTARI_YEARS[currentLordIdx];
        }

        return mahadasas;
    }

    private static void calculateAshtottariAntardasas(DasaPeriod parent, int mdLordIdx, double scaleFactor) {
        LocalDate currentStart = parent.getStartDate();
        int adLordIdx = mdLordIdx;
        for (int i = 0; i < 8; i++) {
            double adYears = (ASHTOTTARI_YEARS[mdLordIdx] * ASHTOTTARI_YEARS[adLordIdx]) / 108.0;
            double scaledAdYears = adYears * scaleFactor;
            LocalDate currentEnd = currentStart.plusDays((long) (scaledAdYears * 365.25));

            if (i == 7 || currentEnd.isAfter(parent.getEndDate())) {
                currentEnd = parent.getEndDate();
            }

            parent.getAntardasas().add(new DasaPeriod(ASHTOTTARI_LORDS[adLordIdx], currentStart, currentEnd));
            currentStart = currentEnd;
            adLordIdx = (adLordIdx + 1) % 8;
        }
    }

    private static int get28NakshatraIndex(double lon) {
        if (lon >= 266.666667 && lon < 276.666667) {
            return 20; // Uttara Ashadha (reduced span)
        } else if (lon >= 276.666667 && lon < 280.902778) {
            return 21; // Abhijit
        } else if (lon >= 280.902778 && lon < 293.333333) {
            return 22; // Shravana (extended span)
        } else {
            int idx = (int) (lon / 13.33333333);
            if (idx >= 21) {
                return idx + 1; // Shift to make room for Abhijit
            }
            return idx;
        }
    }

    private static double get28NakshatraFraction(double lon, int nak28Idx) {
        switch (nak28Idx) {
            case 20: // Uttara Ashadha
                return (lon - 266.666667) / 10.0;
            case 21: // Abhijit
                return (lon - 276.666667) / 4.236111;
            case 22: // Shravana
                return (lon - 280.902778) / 12.430555;
            default:
                return (lon % 13.33333333) / 13.33333333;
        }
    }

    private static int getAshtottariLordIndex(int nak28Idx) {
        // Starts from Ardra (index 5)
        int offset = (nak28Idx - 5 + 28) % 28;
        if (offset < 3) return 0;  // Moon (Ardra, Punarvasu, Pushya)
        if (offset < 6) return 1;  // Mars (Ashlesha, Magha, Purva Phalguni)
        if (offset < 9) return 2;  // Mercury (Uttara Phalguni, Hasta, Chitra)
        if (offset < 12) return 3; // Saturn (Swati, Vishakha, Anuradha)
        if (offset < 15) return 4; // Jupiter (Jyeshtha, Mula, Purva Ashadha)
        if (offset < 18) return 5; // Rahu (Uttara Ashadha, Abhijit, Shravana)
        if (offset < 25) return 6; // Venus (Dhanishta, Shatabhisha, Purva Bhadrapada, ... Bharani)
        return 7;                  // Sun (Krittika, Rohini, Mrigashira)
    }
}
