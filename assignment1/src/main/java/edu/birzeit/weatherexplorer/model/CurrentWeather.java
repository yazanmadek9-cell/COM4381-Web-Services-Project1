package edu.birzeit.weatherexplorer.model;

public record CurrentWeather(
        String time,
        Double temperature,
        Double feelsLike,
        Integer humidity,
        Double precipitation,
        Integer weatherCode,
        Double windSpeed,
        Integer isDay
) { }
