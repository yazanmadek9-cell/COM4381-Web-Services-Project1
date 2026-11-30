package edu.birzeit.weatherexplorer.model;

import com.google.gson.JsonObject;

import java.util.List;

/** Parsed forecast data plus the original JSON response for inspection. */
public record WeatherForecast(
        Location location,
        CurrentWeather current,
        List<DailyForecast> daily,
        List<HourlyForecast> hourly,
        String timezone,
        String temperatureUnit,
        String windSpeedUnit,
        String precipitationUnit,
        JsonObject rawJson,
        String requestUrl
) { }
