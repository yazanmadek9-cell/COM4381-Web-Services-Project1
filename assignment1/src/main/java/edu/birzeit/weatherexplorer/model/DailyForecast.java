package edu.birzeit.weatherexplorer.model;

public record DailyForecast(
        String date,
        Integer weatherCode,
        Double minTemperature,
        Double maxTemperature,
        Double precipitationProbability,
        String sunrise,
        String sunset,
        Double maxWindSpeed
) { }
