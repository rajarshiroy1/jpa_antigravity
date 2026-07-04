package com.jyotish.engine;

public class AstroEngine {

    public static final String[] PLANETS = {
        "Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn", "Rahu", "Ketu"
    };

    public static final String[] ZODIAC_SIGNS = {
        "Aries (Mesha)", "Taurus (Vrishabha)", "Gemini (Mithuna)", "Cancer (Karka)",
        "Leo (Simha)", "Virgo (Kanya)", "Libra (Tula)", "Scorpio (Vrishchika)",
        "Sagittarius (Dhanu)", "Capricorn (Makara)", "Aquarius (Kumbha)", "Pisces (Meena)"
    };

    public static final String[] NAKSHATRAS = {
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra", 
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni", 
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha", 
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha", 
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    };

    public static final String[] NAKSHATRA_RULERS = {
        "Ketu", "Venus", "Sun", "Moon", "Mars", "Rahu", "Jupiter", "Saturn", "Mercury"
    };

    public static class PlanetData {
        public final String name;
        public final double tropicalLongitude;
        public final double siderealLongitude;
        public final int signIndex;
        public final double degreeInSign;
        public final int nakshatraIndex;
        public final int pada;
        public final String nakshatraRuler;

        public PlanetData(String name, double tropicalLongitude, double ayanamsha) {
            this.name = name;
            this.tropicalLongitude = tropicalLongitude;
            this.siderealLongitude = (tropicalLongitude - ayanamsha + 360.0) % 360.0;
            this.signIndex = (int) (siderealLongitude / 30.0);
            this.degreeInSign = siderealLongitude % 30.0;
            this.nakshatraIndex = (int) (siderealLongitude / (13.33333333));
            double nakshatraPos = siderealLongitude % 13.33333333;
            this.pada = 1 + (int) (nakshatraPos / 3.33333333);
            this.nakshatraRuler = NAKSHATRA_RULERS[this.nakshatraIndex % 9];
        }

        @Override
        public String toString() {
            return String.format("%s: %.2f° in %s (Nak: %s-%d, Ruler: %s)", 
                    name, degreeInSign, ZODIAC_SIGNS[signIndex], NAKSHATRAS[nakshatraIndex], pada, nakshatraRuler);
        }
    }

    // Helper class for Keplerian elements
    private static class OrbitalElements {
        double a, e, I, L, w, omega; // semi-major axis, eccentricity, inclination, mean longitude, longitude of perihelion, longitude of ascending node

        OrbitalElements(double a0, double aRate, double e0, double eRate, double i0, double iRate,
                        double L0, double LRate, double w0, double wRate, double omega0, double omegaRate, double T) {
            this.a = a0 + aRate * T;
            this.e = e0 + eRate * T;
            this.I = Math.toRadians((i0 + iRate * T) % 360.0);
            this.L = Math.toRadians((L0 + LRate * T) % 360.0);
            this.w = Math.toRadians((w0 + wRate * T) % 360.0);
            this.omega = Math.toRadians((omega0 + omegaRate * T) % 360.0);
        }
    }

    public static double calculateJulianDate(int year, int month, int day, int hour, int minute, double second) {
        if (month <= 2) {
            year -= 1;
            month += 12;
        }
        double A = Math.floor(year / 100.0);
        double B = 2.0 - A + Math.floor(A / 4.0);
        double jd = Math.floor(365.25 * (year + 4716)) + Math.floor(30.6001 * (month + 1)) + day + B - 1524.5;
        double dayFraction = (hour + minute / 60.0 + second / 3600.0) / 24.0;
        return jd + dayFraction;
    }

    public static double calculateObliquity(double T) {
        // Obliquity of the Ecliptic in degrees
        double eps = 23.4392911 - (46.8150 * T - 0.00059 * T * T + 0.001813 * T * T * T) / 3600.0;
        return Math.toRadians(eps);
    }

    public static double calculateAyanamsha(double T, String type) {
        // Lahiri Ayanamsha at J2000 is 23.85708
        double lahiri = 23.85708 + 1.396974 * T + 0.0003086 * T * T;
        if ("KP".equalsIgnoreCase(type)) {
            return lahiri - 0.095; // Standard KP Ayanamsha offset
        }
        return lahiri; // Default Lahiri
    }

    public static double calculateLagna(double jd, double longitude, double latitude, double T, double ayanamsha) {
        // Greenwich Mean Sidereal Time in degrees
        double gmst = 280.46061837 + 360.98564736629 * (jd - 2451545.0) + 0.000387933 * T * T - T * T * T / 38710000.0;
        gmst = (gmst + 360.0) % 360.0;

        // Local Sidereal Time in degrees
        double lst = (gmst + longitude + 360.0) % 360.0;
        double lstRad = Math.toRadians(lst);
        double latRad = Math.toRadians(latitude);
        double eps = calculateObliquity(T);

        // Calculate tropical Ascendant (Lagna)
        double num = -Math.cos(lstRad);
        double den = Math.sin(lstRad) * Math.cos(eps) + Math.tan(latRad) * Math.sin(eps);
        double lagnaTropical = Math.toDegrees(Math.atan2(num, den));
        if (lagnaTropical < 0) {
            lagnaTropical += 360.0;
        }

        // Return sidereal Lagna
        return (lagnaTropical - ayanamsha + 360.0) % 360.0;
    }

    // Solves Kepler's Equation E - e * sin(E) = M
    private static double solveKepler(double M, double e) {
        double E = M;
        for (int i = 0; i < 5; i++) {
            E = M + e * Math.sin(E);
        }
        return E;
    }

    // Calculates geocentric tropical coordinates for a planet
    private static double[] calculateHeliocentric(OrbitalElements el) {
        double E = solveKepler(el.L - el.w, el.e);
        double argPerihelion = el.w - el.omega;

        // Position in orbital plane
        double xOrb = el.a * (Math.cos(E) - el.e);
        double yOrb = el.a * Math.sqrt(1 - el.e * el.e) * Math.sin(E);

        // Rotate to heliocentric ecliptic J2000 coordinates
        double cosArg = Math.cos(argPerihelion);
        double sinArg = Math.sin(argPerihelion);
        double cosNode = Math.cos(el.omega);
        double sinNode = Math.sin(el.omega);
        double cosI = Math.cos(el.I);
        double sinI = Math.sin(el.I);

        double xH = xOrb * (cosArg * cosNode - sinArg * sinNode * cosI) - yOrb * (sinArg * cosNode + cosArg * sinNode * cosI);
        double yH = xOrb * (cosArg * sinNode + sinArg * cosNode * cosI) - yOrb * (sinArg * sinNode - cosArg * cosNode * cosI);
        double zH = xOrb * (sinArg * sinI) + yOrb * (cosArg * sinI);

        return new double[]{xH, yH, zH};
    }

    // Returns array of tropical longitudes for all 9 planets
    public static double[] calculateTropicalLongitudes(double jd, double T) {
        // Compute heliocentric J2000 positions for Earth and planets
        // Earth (represented by parameters for Earth+Moon barycenter relative to Sun)
        OrbitalElements earth = new OrbitalElements(
                1.00000261, -0.00000003, 0.01671123, -0.00003804, -0.00001531, -0.01294668,
                100.46457166, 35999.37244981, 102.93768193, 0.32327364, 0.0, 0.0, T);
        double[] rEarth = calculateHeliocentric(earth);

        // Mercury
        OrbitalElements merc = new OrbitalElements(
                0.38709893, 0.0, 0.20563069, 0.00002040, 7.00487, 0.00607,
                252.2503235, 149472.67414, 77.45645, 0.15901, 48.33167, -0.12526, T);
        double[] rMerc = calculateHeliocentric(merc);

        // Venus
        OrbitalElements ven = new OrbitalElements(
                0.72333199, 0.0, 0.00677323, -0.00004776, 3.39471, 0.00079,
                181.9797385, 58517.81538, 131.53298, 0.00201, 76.68069, -0.27769, T);
        double[] rVen = calculateHeliocentric(ven);

        // Mars
        OrbitalElements mars = new OrbitalElements(
                1.52366231, 0.0, 0.09341233, 0.00011902, 1.85061, -0.00724,
                355.45332, 19140.302684, 336.04084, 0.44388, 49.57854, -0.29498, T);
        double[] rMars = calculateHeliocentric(mars);

        // Jupiter
        OrbitalElements jup = new OrbitalElements(
                5.20336301, 0.00060737, 0.04839266, -0.00012880, 1.30530, -0.00415,
                34.40438, 3034.74612, 14.75385, 0.19152, 100.55615, 0.20399, T);
        double[] rJup = calculateHeliocentric(jup);

        // Saturn
        OrbitalElements sat = new OrbitalElements(
                9.53707032, -0.00301530, 0.05415060, -0.00036762, 2.48446, 0.00193,
                49.94432, 1222.11379, 92.43194, -0.41897, 113.71504, -0.28867, T);
        double[] rSat = calculateHeliocentric(sat);

        double[] tropicalLongitudes = new double[9];

        // 0. Sun: Geocentric position is opposite to Earth heliocentric
        tropicalLongitudes[0] = (Math.toDegrees(Math.atan2(-rEarth[1], -rEarth[0])) + 360.0) % 360.0;

        // 1. Moon: Calculated with Jean Meeus' high-accuracy perturbation model
        double L_prime = 218.3164477 + 481267.8812237 * T - 0.0015786 * T * T + T * T * T / 538841.0;
        double D = 297.8501921 + 445267.1114034 * T - 0.0018819 * T * T + T * T * T / 545868.0;
        double M_sun = 357.5291092 + 35999.0502909 * T - 0.0001536 * T * T + T * T * T / 24490000.0;
        double M_moon = 134.9633964 + 477198.8675055 * T + 0.0087414 * T * T + T * T * T / 69699.0;
        double F = 93.2720950 + 483202.0175233 * T - 0.0036539 * T * T - T * T * T / 3526000.0;

        double dRad = Math.toRadians(D);
        double msRad = Math.toRadians(M_sun);
        double mmRad = Math.toRadians(M_moon);
        double fRad = Math.toRadians(F);

        double E_factor = 1.0 - 0.002516 * T - 0.0000074 * T * T;

        double deltaL = 6.288774 * Math.sin(mmRad)
                + 1.274027 * Math.sin(2.0 * dRad - mmRad)
                + 0.658309 * Math.sin(2.0 * dRad)
                + 0.213618 * Math.sin(2.0 * mmRad)
                - 0.185116 * Math.sin(msRad) * E_factor
                - 0.114332 * Math.sin(2.0 * fRad)
                + 0.058793 * Math.sin(2.0 * dRad - 2.0 * mmRad)
                + 0.057066 * Math.sin(2.0 * dRad - msRad - mmRad) * E_factor
                + 0.053322 * Math.sin(2.0 * dRad + mmRad)
                + 0.045758 * Math.sin(2.0 * dRad - msRad) * E_factor
                - 0.040923 * Math.sin(msRad - mmRad) * E_factor
                - 0.034720 * Math.sin(dRad)
                - 0.030383 * Math.sin(msRad + mmRad) * E_factor
                + 0.015327 * Math.sin(2.0 * dRad - 2.0 * fRad)
                - 0.012528 * Math.sin(2.0 * fRad - mmRad)
                + 0.010980 * Math.sin(2.0 * fRad + mmRad);

        tropicalLongitudes[1] = (L_prime + deltaL + 360.0) % 360.0;

        // 2-6. Geocentric positions of planets: Heliocentric Planet - Heliocentric Earth
        double[][] helioPlanets = {rMars, rMerc, rJup, rVen, rSat};
        int[] targetIndices = {2, 3, 4, 5, 6}; // Mars, Mercury, Jupiter, Venus, Saturn

        for (int i = 0; i < helioPlanets.length; i++) {
            double[] rPlan = helioPlanets[i];
            double xGeo = rPlan[0] - rEarth[0];
            double yGeo = rPlan[1] - rEarth[1];
            tropicalLongitudes[targetIndices[i]] = (Math.toDegrees(Math.atan2(yGeo, xGeo)) + 360.0) % 360.0;
        }

        // 7. Rahu (Mean Ascending Node of Moon)
        double node = 125.0445550 - 1934.1361849 * T + 0.0020754 * T * T;
        tropicalLongitudes[7] = (node + 360.0) % 360.0;

        // 8. Ketu (Opposite to Rahu)
        tropicalLongitudes[8] = (tropicalLongitudes[7] + 180.0) % 360.0;

        return tropicalLongitudes;
    }

    public static PlanetData[] calculateHoroscope(int year, int month, int day, int hour, int minute, double second,
                                                   double longitude, double latitude, double timezoneOffset, String ayanamshaType) {
        // Convert to UTC
        double localHours = hour + minute / 60.0 + second / 3600.0;
        double utcHours = localHours - timezoneOffset;
        int utcDay = day;
        int utcMonth = month;
        int utcYear = year;

        if (utcHours < 0.0) {
            utcHours += 24.0;
            utcDay -= 1;
            if (utcDay < 1) {
                utcMonth -= 1;
                if (utcMonth < 1) {
                    utcMonth = 12;
                    utcYear -= 1;
                }
                // Simplified day-of-month check for safety
                int[] daysInMonths = {0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
                if ((utcYear % 4 == 0 && utcYear % 100 != 0) || (utcYear % 400 == 0)) {
                    daysInMonths[2] = 29; // Leap year
                }
                utcDay = daysInMonths[utcMonth];
            }
        } else if (utcHours >= 24.0) {
            utcHours -= 24.0;
            utcDay += 1;
            int[] daysInMonths = {0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
            if ((utcYear % 4 == 0 && utcYear % 100 != 0) || (utcYear % 400 == 0)) {
                daysInMonths[2] = 29;
            }
            if (utcDay > daysInMonths[utcMonth]) {
                utcDay = 1;
                utcMonth += 1;
                if (utcMonth > 12) {
                    utcMonth = 1;
                    utcYear += 1;
                }
            }
        }

        int utHour = (int) utcHours;
        int utMinute = (int) ((utcHours - utHour) * 60.0);
        double utSecond = ((utcHours - utHour) * 60.0 - utMinute) * 60.0;

        double jd = calculateJulianDate(utcYear, utcMonth, utcDay, utHour, utMinute, utSecond);
        double T = (jd - 2451545.0) / 36525.0;

        double ayanamsha = calculateAyanamsha(T, ayanamshaType);
        double[] tropLons = calculateTropicalLongitudes(jd, T);

        PlanetData[] results = new PlanetData[10]; // 9 planets + 1 Lagna
        for (int i = 0; i < 9; i++) {
            results[i] = new PlanetData(PLANETS[i], tropLons[i], ayanamsha);
        }

        // Ascendant (Lagna) is index 9
        double lagnaSid = calculateLagna(jd, longitude, latitude, T, ayanamsha);
        results[9] = new PlanetData("Lagna", lagnaSid + ayanamsha, ayanamsha); // results constructor will subtract ayanamsha to get lagnaSid

        return results;
    }
}
