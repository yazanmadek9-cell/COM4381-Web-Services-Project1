package edu.birzeit.weatherexplorer.model;

public record HourlyForecast(
        String time,
        Double temperature,
        Double precipitationProbability,
        Integer weatherCode
) { }
