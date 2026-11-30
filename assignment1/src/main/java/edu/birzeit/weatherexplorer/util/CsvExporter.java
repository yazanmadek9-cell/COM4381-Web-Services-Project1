package edu.birzeit.weatherexplorer.util;

import edu.birzeit.weatherexplorer.model.DailyForecast;
import edu.birzeit.weatherexplorer.model.WeatherForecast;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Exports the seven-day data already received by the application to a local CSV file. */
public final class CsvExporter {
    private CsvExporter() { }

    public static void exportDailyForecast(WeatherForecast forecast, Path destination) throws IOException {
        StringBuilder csv = new StringBuilder();
        csv.append("Date,Condition,Min temperature,Max temperature,Rain probability,Max wind speed,Sunrise,Sunset\n");
        for (DailyForecast day : forecast.daily()) {
            csv.append(cell(day.date())).append(',')
                    .append(cell(WeatherCodeMapper.description(day.weatherCode()))).append(',')
                    .append(cell(day.minTemperature())).append(',')
                    .append(cell(day.maxTemperature())).append(',')
                    .append(cell(day.precipitationProbability())).append(',')
                    .append(cell(day.maxWindSpeed())).append(',')
                    .append(cell(day.sunrise())).append(',')
                    .append(cell(day.sunset())).append('\n');
        }
        Files.writeString(destination, csv.toString(), StandardCharsets.UTF_8);
    }

    private static String cell(Object value) {
        if (value == null) return "";
        String text = value.toString();
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
