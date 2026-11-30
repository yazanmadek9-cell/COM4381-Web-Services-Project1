package edu.birzeit.weatherexplorer.model;

/** A location returned by Open-Meteo's Geocoding API. */
public record Location(
        String name,
        String admin1,
        String country,
        String countryCode,
        double latitude,
        double longitude,
        String timezone
) {
    public String displayName() {
        StringBuilder value = new StringBuilder(name == null ? "Unknown location" : name);
        if (admin1 != null && !admin1.isBlank() && !admin1.equalsIgnoreCase(name)) {
            value.append(", ").append(admin1);
        }
        if (country != null && !country.isBlank()) {
            value.append(", ").append(country);
        }
        return value.toString();
    }

    @Override
    public String toString() {
        return displayName();
    }
}
