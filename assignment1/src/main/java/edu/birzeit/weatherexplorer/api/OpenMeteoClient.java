package edu.birzeit.weatherexplorer.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import edu.birzeit.weatherexplorer.model.CurrentWeather;
import edu.birzeit.weatherexplorer.model.DailyForecast;
import edu.birzeit.weatherexplorer.model.HourlyForecast;
import edu.birzeit.weatherexplorer.model.Location;
import edu.birzeit.weatherexplorer.model.WeatherForecast;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Small REST client for Open-Meteo Geocoding and Weather Forecast APIs.
 * It uses HTTP GET and requests JSON representations.
 */
public final class OpenMeteoClient {
    public static final String GEOCODING_ROOT = "https://geocoding-api.open-meteo.com";
    public static final String GEOCODING_PATH = "/v1/search";
    public static final String FORECAST_ROOT = "https://api.open-meteo.com";
    public static final String FORECAST_PATH = "/v1/forecast";

    private final HttpClient httpClient;

    public OpenMeteoClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(12))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public List<Location> searchLocations(String searchTerm) throws IOException, InterruptedException {
        if (searchTerm == null || searchTerm.isBlank()) {
            throw new IllegalArgumentException("Enter a city or place name first.");
        }

        String query = "name=" + encode(searchTerm.trim())
                + "&count=10&language=en&format=json";
        String url = GEOCODING_ROOT + GEOCODING_PATH + "?" + query;
        JsonObject root = getJson(url, "location search");

        List<Location> locations = new ArrayList<>();
        JsonArray results = root.has("results") && root.get("results").isJsonArray()
                ? root.getAsJsonArray("results") : new JsonArray();

        for (JsonElement element : results) {
            if (!element.isJsonObject()) continue;
            JsonObject item = element.getAsJsonObject();
            String name = string(item, "name");
            Double latitude = number(item, "latitude");
            Double longitude = number(item, "longitude");
            if (name == null || latitude == null || longitude == null) continue;
            locations.add(new Location(
                    name,
                    string(item, "admin1"),
                    string(item, "country"),
                    string(item, "country_code"),
                    latitude,
                    longitude,
                    string(item, "timezone")
            ));
        }
        return locations;
    }

    public WeatherForecast getForecast(Location location, boolean fahrenheit)
            throws IOException, InterruptedException {
        if (location == null) throw new IllegalArgumentException("Choose a location first.");

        String temperatureUnit = fahrenheit ? "fahrenheit" : "celsius";
        String query = "latitude=" + location.latitude()
                + "&longitude=" + location.longitude()
                + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m,is_day"
                + "&hourly=temperature_2m,precipitation_probability,weather_code"
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset,wind_speed_10m_max"
                + "&temperature_unit=" + temperatureUnit
                + "&wind_speed_unit=kmh"
                + "&precipitation_unit=mm"
                + "&timezone=auto&forecast_days=7";
        String url = FORECAST_ROOT + FORECAST_PATH + "?" + query;
        JsonObject root = getJson(url, "weather forecast");

        CurrentWeather current = parseCurrent(root);
        List<DailyForecast> daily = parseDaily(root);
        List<HourlyForecast> hourly = parseHourly(root);

        String timezone = string(root, "timezone");
        JsonObject currentUnits = object(root, "current_units");
        JsonObject dailyUnits = object(root, "daily_units");
        String tempUnit = firstNonBlank(string(currentUnits, "temperature_2m"),
                string(dailyUnits, "temperature_2m_max"), fahrenheit ? "°F" : "°C");
        String windUnit = firstNonBlank(string(currentUnits, "wind_speed_10m"), "km/h");
        String precipitationUnit = firstNonBlank(string(currentUnits, "precipitation"), "mm");

        return new WeatherForecast(location, current, daily, hourly, timezone,
                tempUnit, windUnit, precipitationUnit, root, url);
    }

    private JsonObject getJson(String url, String operation) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(25))
                .header("Accept", "application/json")
                .header("User-Agent", "WeatherExplorer-Birzeit-Student-Project/1.0")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String detail = "";
            try {
                JsonObject error = JsonParser.parseString(response.body()).getAsJsonObject();
                detail = firstNonBlank(string(error, "reason"), string(error, "message"), "");
            } catch (RuntimeException ignored) {
                // The server may return a non-JSON error page.
            }
            String message = "Open-Meteo " + operation + " failed (HTTP " + response.statusCode() + ").";
            if (!detail.isBlank()) message += " " + detail;
            if (response.statusCode() == 429) message += " Please wait a moment before trying again.";
            if (response.statusCode() >= 500) message += " The weather service may be temporarily unavailable.";
            throw new OpenMeteoException(response.statusCode(), message);
        }

        try {
            JsonElement parsed = JsonParser.parseString(response.body());
            if (!parsed.isJsonObject()) throw new IOException("The API returned an unexpected JSON structure.");
            JsonObject root = parsed.getAsJsonObject();
            if (root.has("error") && root.get("error").getAsBoolean()) {
                throw new IOException(firstNonBlank(string(root, "reason"), "The API rejected the request."));
            }
            return root;
        } catch (IllegalStateException | com.google.gson.JsonParseException exception) {
            throw new IOException("Could not read the JSON response from Open-Meteo.", exception);
        }
    }

    private static CurrentWeather parseCurrent(JsonObject root) throws IOException {
        JsonObject current = object(root, "current");
        if (current == null) throw new IOException("The API response did not include current weather data.");
        return new CurrentWeather(
                string(current, "time"), number(current, "temperature_2m"),
                number(current, "apparent_temperature"), integer(current, "relative_humidity_2m"),
                number(current, "precipitation"), integer(current, "weather_code"),
                number(current, "wind_speed_10m"), integer(current, "is_day")
        );
    }

    private static List<DailyForecast> parseDaily(JsonObject root) {
        List<DailyForecast> values = new ArrayList<>();
        JsonObject daily = object(root, "daily");
        if (daily == null || !daily.has("time") || !daily.get("time").isJsonArray()) return values;
        JsonArray times = daily.getAsJsonArray("time");
        for (int i = 0; i < times.size(); i++) {
            values.add(new DailyForecast(
                    arrayString(daily, "time", i), arrayInteger(daily, "weather_code", i),
                    arrayNumber(daily, "temperature_2m_min", i),
                    arrayNumber(daily, "temperature_2m_max", i),
                    arrayNumber(daily, "precipitation_probability_max", i),
                    arrayString(daily, "sunrise", i), arrayString(daily, "sunset", i),
                    arrayNumber(daily, "wind_speed_10m_max", i)
            ));
        }
        return values;
    }

    private static List<HourlyForecast> parseHourly(JsonObject root) {
        List<HourlyForecast> values = new ArrayList<>();
        JsonObject hourly = object(root, "hourly");
        if (hourly == null || !hourly.has("time") || !hourly.get("time").isJsonArray()) return values;
        JsonArray times = hourly.getAsJsonArray("time");
        for (int i = 0; i < times.size(); i++) {
            values.add(new HourlyForecast(
                    arrayString(hourly, "time", i), arrayNumber(hourly, "temperature_2m", i),
                    arrayNumber(hourly, "precipitation_probability", i),
                    arrayInteger(hourly, "weather_code", i)
            ));
        }
        return values;
    }

    private static JsonObject object(JsonObject parent, String key) {
        return parent != null && parent.has(key) && parent.get(key).isJsonObject()
                ? parent.getAsJsonObject(key) : null;
    }

    private static String string(JsonObject parent, String key) {
        if (parent == null || !parent.has(key) || parent.get(key).isJsonNull()) return null;
        try { return parent.get(key).getAsString(); }
        catch (RuntimeException ignored) { return null; }
    }

    private static Double number(JsonObject parent, String key) {
        if (parent == null || !parent.has(key) || parent.get(key).isJsonNull()) return null;
        try { return parent.get(key).getAsDouble(); }
        catch (RuntimeException ignored) { return null; }
    }

    private static Integer integer(JsonObject parent, String key) {
        if (parent == null || !parent.has(key) || parent.get(key).isJsonNull()) return null;
        try { return parent.get(key).getAsInt(); }
        catch (RuntimeException ignored) { return null; }
    }

    private static String arrayString(JsonObject parent, String key, int index) {
        JsonArray array = parent.has(key) && parent.get(key).isJsonArray() ? parent.getAsJsonArray(key) : null;
        if (array == null || index >= array.size() || array.get(index).isJsonNull()) return null;
        try { return array.get(index).getAsString(); }
        catch (RuntimeException ignored) { return null; }
    }

    private static Double arrayNumber(JsonObject parent, String key, int index) {
        JsonArray array = parent.has(key) && parent.get(key).isJsonArray() ? parent.getAsJsonArray(key) : null;
        if (array == null || index >= array.size() || array.get(index).isJsonNull()) return null;
        try { return array.get(index).getAsDouble(); }
        catch (RuntimeException ignored) { return null; }
    }

    private static Integer arrayInteger(JsonObject parent, String key, int index) {
        JsonArray array = parent.has(key) && parent.get(key).isJsonArray() ? parent.getAsJsonArray(key) : null;
        if (array == null || index >= array.size() || array.get(index).isJsonNull()) return null;
        try { return array.get(index).getAsInt(); }
        catch (RuntimeException ignored) { return null; }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) if (value != null && !value.isBlank()) return value;
        return "";
    }
}
