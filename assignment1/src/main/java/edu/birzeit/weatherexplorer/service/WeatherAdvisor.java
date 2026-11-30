package edu.birzeit.weatherexplorer.service;

import edu.birzeit.weatherexplorer.model.DailyForecast;
import edu.birzeit.weatherexplorer.model.WeatherForecast;

import java.util.Comparator;
import java.util.Optional;

/**
 * A transparent student-created heuristic for outdoor planning.
 * This score is NOT an official Open-Meteo value or a meteorological warning.
 */
public final class WeatherAdvisor {
    private WeatherAdvisor() { }

    public static int outdoorScore(DailyForecast day) {
        return outdoorScore(day, "°C");
    }

    public static int outdoorScore(DailyForecast day, String temperatureUnit) {
        if (day == null) return 0;
        Double maxC = toCelsius(day.maxTemperature(), temperatureUnit);
        Double minC = toCelsius(day.minTemperature(), temperatureUnit);
        double score = 100.0;

        if (day.precipitationProbability() != null) {
            score -= day.precipitationProbability() * 0.55;
        }
        if (day.maxWindSpeed() != null) {
            score -= Math.max(0.0, day.maxWindSpeed() - 15.0) * 1.1;
        }
        if (maxC != null) {
            if (maxC < 18.0) score -= (18.0 - maxC) * 1.7;
            if (maxC > 30.0) score -= (maxC - 30.0) * 2.0;
        }
        if (minC != null && minC < 5.0) score -= 5.0;

        Integer code = day.weatherCode();
        if (code != null) {
            if (code >= 95) score -= 35.0;
            else if ((code >= 65 && code <= 67) || (code >= 82 && code <= 86)) score -= 25.0;
            else if ((code >= 51 && code <= 57) || (code >= 61 && code <= 63) || code == 80 || code == 81) score -= 15.0;
            else if (code == 45 || code == 48 || (code >= 71 && code <= 77)) score -= 10.0;
        }
        return (int) Math.round(Math.max(0.0, Math.min(100.0, score)));
    }

    private static Double toCelsius(Double value, String unit) {
        if (value == null) return null;
        return "°F".equals(unit) || "fahrenheit".equalsIgnoreCase(unit)
                ? (value - 32.0) * 5.0 / 9.0 : value;
    }

    public static String rating(int score) {
        if (score >= 80) return "Excellent for outdoor plans";
        if (score >= 65) return "Good for outdoor plans";
        if (score >= 45) return "Fair — check conditions";
        return "Not ideal for outdoor plans";
    }

    public static String advice(int score) {
        if (score >= 80) return "A strong day for walking, sightseeing, or outdoor activities.";
        if (score >= 65) return "Outdoor plans look reasonable. Keep an eye on rain and wind.";
        if (score >= 45) return "Consider a flexible plan and prepare for changing conditions.";
        return "Consider an indoor alternative or choose another day.";
    }

    public static Optional<DailyForecast> bestDay(WeatherForecast forecast) {
        if (forecast == null || forecast.daily() == null) return Optional.empty();
        return forecast.daily().stream().max(Comparator.comparingInt(day -> outdoorScore(day, forecast.temperatureUnit())));
    }
}
