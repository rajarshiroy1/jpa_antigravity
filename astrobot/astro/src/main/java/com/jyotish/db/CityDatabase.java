package com.jyotish.db;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CityDatabase {

    public static class City implements Comparable<City> {
        private final String name;
        private final double latitude; // positive for North, negative for South
        private final double longitude; // positive for East, negative for West
        private final double timezoneOffset; // hours relative to UTC (e.g. +5.5 for IST)

        public City(String name, double latitude, double longitude, double timezoneOffset) {
            this.name = name;
            this.latitude = latitude;
            this.longitude = longitude;
            this.timezoneOffset = timezoneOffset;
        }

        public String getName() { return name; }
        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
        public double getTimezoneOffset() { return timezoneOffset; }

        @Override
        public String toString() {
            return String.format("%s (Lat: %.2f°, Lon: %.2f°, UTC%+.1f)", 
                    name, latitude, longitude, timezoneOffset);
        }

        @Override
        public int compareTo(City o) {
            return this.name.compareTo(o.name);
        }
    }

    private static final List<City> cities = new ArrayList<>();

    static {
        // Indian Cities
        cities.add(new City("Ahmedabad, India", 23.0225, 72.5714, 5.5));
        cities.add(new City("Amritsar, India", 31.6340, 74.8723, 5.5));
        cities.add(new City("Bengaluru, India", 12.9716, 77.5946, 5.5));
        cities.add(new City("Bhopal, India", 23.2599, 77.4126, 5.5));
        cities.add(new City("Bhubaneswar, India", 20.2961, 85.8245, 5.5));
        cities.add(new City("Chennai, India", 13.0827, 80.2707, 5.5));
        cities.add(new City("Dehradun, India", 30.3165, 78.0322, 5.5));
        cities.add(new City("Guwahati, India", 26.1445, 91.7362, 5.5));
        cities.add(new City("Hyderabad, India", 17.3850, 78.4867, 5.5));
        cities.add(new City("Indore, India", 22.7196, 75.8577, 5.5));
        cities.add(new City("Jaipur, India", 26.9124, 75.7873, 5.5));
        cities.add(new City("Jammu, India", 32.7266, 74.8570, 5.5));
        cities.add(new City("Kanpur, India", 26.4499, 80.3319, 5.5));
        cities.add(new City("Kochi, India", 9.9312, 76.2673, 5.5));
        cities.add(new City("Kolkata, India", 22.5726, 88.3639, 5.5));
        cities.add(new City("Lucknow, India", 26.8467, 80.9462, 5.5));
        cities.add(new City("Mumbai, India", 19.0760, 72.8777, 5.5));
        cities.add(new City("Nagpur, India", 21.1458, 79.0882, 5.5));
        cities.add(new City("New Delhi, India", 28.6139, 77.2090, 5.5));
        cities.add(new City("Patna, India", 25.5941, 85.1376, 5.5));
        cities.add(new City("Pune, India", 18.5204, 73.8567, 5.5));
        cities.add(new City("Ranchi, India", 23.3441, 85.3096, 5.5));
        cities.add(new City("Srinagar, India", 34.0837, 74.7973, 5.5));
        cities.add(new City("Surat, India", 21.1702, 72.8311, 5.5));
        cities.add(new City("Thiruvananthapuram, India", 8.5241, 76.9366, 5.5));
        cities.add(new City("Varanasi, India", 25.3176, 82.9739, 5.5));
        cities.add(new City("Visakhapatnam, India", 17.6868, 83.2185, 5.5));

        // Tier 2 & Tier 3 Cities
        cities.add(new City("Asansol, India", 23.6739, 86.9524, 5.5));
        cities.add(new City("Agra, India", 27.1767, 78.0081, 5.5));
        cities.add(new City("Ajmer, India", 26.4498, 74.6387, 5.5));
        cities.add(new City("Aligarh, India", 27.8974, 78.0880, 5.5));
        cities.add(new City("Allahabad, India", 25.4358, 81.8463, 5.5));
        cities.add(new City("Amravati, India", 20.9374, 77.7796, 5.5));
        cities.add(new City("Aurangabad, India", 19.8762, 75.3433, 5.5));
        cities.add(new City("Bareilly, India", 28.3670, 79.4304, 5.5));
        cities.add(new City("Belagavi, India", 15.8497, 74.4977, 5.5));
        cities.add(new City("Bhavnagar, India", 21.7645, 72.1519, 5.5));
        cities.add(new City("Bikaner, India", 28.0166, 73.3119, 5.5));
        cities.add(new City("Bilaspur, India", 22.0790, 82.1391, 5.5));
        cities.add(new City("Bokaro, India", 23.6693, 86.1511, 5.5));
        cities.add(new City("Coimbatore, India", 11.0168, 76.9558, 5.5));
        cities.add(new City("Cuttack, India", 20.4625, 85.8830, 5.5));
        cities.add(new City("Dhanbad, India", 23.7957, 86.4304, 5.5));
        cities.add(new City("Durgapur, India", 23.5204, 87.3119, 5.5));
        cities.add(new City("Erode, India", 11.3410, 77.7172, 5.5));
        cities.add(new City("Faridabad, India", 28.4089, 77.3178, 5.5));
        cities.add(new City("Firozabad, India", 27.1508, 78.4005, 5.5));
        cities.add(new City("Gaya, India", 24.7914, 84.9997, 5.5));
        cities.add(new City("Ghaziabad, India", 28.6692, 77.4538, 5.5));
        cities.add(new City("Gorakhpur, India", 26.7606, 83.3731, 5.5));
        cities.add(new City("Guntur, India", 16.3067, 80.4365, 5.5));
        cities.add(new City("Gwalior, India", 26.2183, 78.1828, 5.5));
        cities.add(new City("Hubli, India", 15.3647, 75.1240, 5.5));
        cities.add(new City("Jabalpur, India", 22.1760, 79.9300, 5.5));
        cities.add(new City("Jalandhar, India", 31.3260, 75.5762, 5.5));
        cities.add(new City("Jalgaon, India", 21.0077, 75.5626, 5.5));
        cities.add(new City("Jamnagar, India", 22.4707, 70.0577, 5.5));
        cities.add(new City("Jamshedpur, India", 22.8046, 86.2029, 5.5));
        cities.add(new City("Jhansi, India", 25.4484, 78.5685, 5.5));
        cities.add(new City("Jodhpur, India", 26.2389, 73.0243, 5.5));
        cities.add(new City("Kakinada, India", 16.9891, 82.2475, 5.5));
        cities.add(new City("Kannur, India", 11.8745, 75.3704, 5.5));
        cities.add(new City("Kharagpur, India", 22.3302, 87.3237, 5.5));
        cities.add(new City("Kolhapur, India", 16.7050, 74.2433, 5.5));
        cities.add(new City("Kollam, India", 8.8932, 76.6141, 5.5));
        cities.add(new City("Kota, India", 25.2138, 75.8648, 5.5));
        cities.add(new City("Kozhikode, India", 11.2588, 75.7804, 5.5));
        cities.add(new City("Kurnool, India", 15.8281, 78.0373, 5.5));
        cities.add(new City("Latur, India", 18.4088, 76.5604, 5.5));
        cities.add(new City("Ludhiana, India", 30.9010, 75.8573, 5.5));
        cities.add(new City("Madurai, India", 9.9252, 78.1198, 5.5));
        cities.add(new City("Mangaluru, India", 12.9141, 74.8560, 5.5));
        cities.add(new City("Mathura, India", 27.4924, 77.6737, 5.5));
        cities.add(new City("Meerut, India", 28.9845, 77.7064, 5.5));
        cities.add(new City("Moradabad, India", 28.8351, 78.7732, 5.5));
        cities.add(new City("Muzaffarpur, India", 26.1197, 85.3910, 5.5));
        cities.add(new City("Mysuru, India", 12.2958, 76.6394, 5.5));
        cities.add(new City("Nanded, India", 19.1383, 77.3210, 5.5));
        cities.add(new City("Nashik, India", 19.9975, 73.7898, 5.5));
        cities.add(new City("Nellore, India", 14.4426, 79.9865, 5.5));
        cities.add(new City("Noida, India", 28.5355, 77.3910, 5.5));
        cities.add(new City("Puducherry, India", 11.9416, 79.8083, 5.5));
        cities.add(new City("Purulia, India", 23.3322, 86.3606, 5.5));
        cities.add(new City("Raipur, India", 21.2514, 81.6296, 5.5));
        cities.add(new City("Rajahmundry, India", 17.0005, 81.8040, 5.5));
        cities.add(new City("Rajkot, India", 22.3039, 70.8022, 5.5));
        cities.add(new City("Rourkela, India", 22.2604, 84.8536, 5.5));
        cities.add(new City("Salem, India", 11.6643, 78.1460, 5.5));
        cities.add(new City("Sangli, India", 16.8524, 74.5815, 5.5));
        cities.add(new City("Saharanpur, India", 29.9640, 77.5460, 5.5));
        cities.add(new City("Shimla, India", 31.1048, 77.1734, 5.5));
        cities.add(new City("Siliguri, India", 26.7271, 88.3953, 5.5));
        cities.add(new City("Solapur, India", 17.6599, 75.9064, 5.5));
        cities.add(new City("Thanjavur, India", 10.7870, 79.1378, 5.5));
        cities.add(new City("Thrissur, India", 10.5276, 76.2144, 5.5));
        cities.add(new City("Tiruchirappalli, India", 10.7905, 78.7047, 5.5));
        cities.add(new City("Tirunelveli, India", 8.7139, 77.7567, 5.5));
        cities.add(new City("Tirupati, India", 13.6288, 79.4192, 5.5));
        cities.add(new City("Tiruppur, India", 11.1085, 77.3411, 5.5));
        cities.add(new City("Tumakuru, India", 13.3379, 77.1173, 5.5));
        cities.add(new City("Udaipur, India", 24.5854, 73.7125, 5.5));
        cities.add(new City("Ujjain, India", 23.1760, 75.7885, 5.5));
        cities.add(new City("Vellore, India", 12.9165, 79.1325, 5.5));
        cities.add(new City("Vijayawada, India", 16.5062, 80.6480, 5.5));
        cities.add(new City("Warangal, India", 18.0000, 79.5800, 5.5));

        // Global Cities
        cities.add(new City("Auckland, New Zealand", -36.8485, 174.7633, 12.0));
        cities.add(new City("Beijing, China", 39.9042, 116.4074, 8.0));
        cities.add(new City("Berlin, Germany", 52.5200, 13.4050, 1.0));
        cities.add(new City("Cairo, Egypt", 30.0444, 31.2357, 2.0));
        cities.add(new City("Cape Town, South Africa", -33.9249, 18.4241, 2.0));
        cities.add(new City("Chicago, USA", 41.8781, -87.6298, -6.0));
        cities.add(new City("Dubai, UAE", 25.2048, 55.2708, 4.0));
        cities.add(new City("Hong Kong, S.A.R.", 22.3193, 114.1694, 8.0));
        cities.add(new City("Johannesburg, South Africa", -26.2041, 28.0473, 2.0));
        cities.add(new City("London, UK", 51.5074, -0.1278, 0.0));
        cities.add(new City("Los Angeles, USA", 34.0522, -118.2437, -8.0));
        cities.add(new City("Moscow, Russia", 55.7558, 37.6173, 3.0));
        cities.add(new City("Nairobi, Kenya", -1.2921, 36.8219, 3.0));
        cities.add(new City("New York, USA", 40.7128, -74.0060, -5.0));
        cities.add(new City("Paris, France", 48.8566, 2.3522, 1.0));
        cities.add(new City("Rio de Janeiro, Brazil", -22.9068, -43.1729, -3.0));
        cities.add(new City("Rome, Italy", 41.9028, 12.4964, 1.0));
        cities.add(new City("San Francisco, USA", 37.7749, -122.4194, -8.0));
        cities.add(new City("Sao Paulo, Brazil", -23.5505, -46.6333, -3.0));
        cities.add(new City("Seattle, USA", 47.6062, -122.3321, -8.0));
        cities.add(new City("Seoul, South Korea", 37.5665, 126.9780, 9.0));
        cities.add(new City("Singapore, Singapore", 1.3521, 103.8198, 8.0));
        cities.add(new City("Sydney, Australia", -33.8688, 151.2093, 10.0));
        cities.add(new City("Tokyo, Japan", 35.6762, 139.6503, 9.0));
        cities.add(new City("Toronto, Canada", 43.6532, -79.3832, -5.0));
        cities.add(new City("Vancouver, Canada", 49.2827, -123.1207, -8.0));
        
        Collections.sort(cities);
    }

    public static List<City> getAllCities() {
        return Collections.unmodifiableList(cities);
    }

    public static City findCityByName(String name) {
        for (City city : cities) {
            if (city.getName().equalsIgnoreCase(name)) {
                return city;
            }
        }
        return null;
    }
}
