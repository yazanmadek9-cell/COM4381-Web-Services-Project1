package edu.birzeit.weatherexplorer;

import edu.birzeit.weatherexplorer.model.DailyForecast;
import edu.birzeit.weatherexplorer.service.WeatherAdvisor;
import edu.birzeit.weatherexplorer.util.WeatherCodeMapper;

/** Lightweight dependency-free smoke tests. Run with assertions enabled after compiling. */
public final class WeatherAdvisorSelfTest {
    private WeatherAdvisorSelfTest() { }

    public static void main(String[] args) {
        DailyForecast pleasant = new DailyForecast("2026-12-01", 0, 18.0, 25.0, 5.0,
                "2026-12-01T06:30", "2026-12-01T16:40", 10.0);
        DailyForecast stormy = new DailyForecast("2026-12-02", 95, 10.0, 15.0, 90.0,
                null, null, 45.0);

        int pleasantScore = WeatherAdvisor.outdoorScore(pleasant);
        int stormyScore = WeatherAdvisor.outdoorScore(stormy);

        DailyForecast pleasantF = new DailyForecast(pleasant.date(), pleasant.weatherCode(), 64.4, 77.0,
                pleasant.precipitationProbability(), pleasant.sunrise(), pleasant.sunset(), pleasant.maxWindSpeed());
        if (pleasantScore != WeatherAdvisor.outdoorScore(pleasantF, "°F")) {
            throw new AssertionError("Outdoor score must not change when temperature units change.");
        }
        if (pleasantScore <= stormyScore) throw new AssertionError("Pleasant conditions should score higher than stormy conditions.");
        if (pleasantScore < 0 || pleasantScore > 100 || stormyScore < 0 || stormyScore > 100) {
            throw new AssertionError("Outdoor score must stay between 0 and 100.");
        }
        if (!"Clear sky".equals(WeatherCodeMapper.description(0))) {
            throw new AssertionError("WMO code 0 should map to Clear sky.");
        }
        if (!"Thunderstorm".equals(WeatherCodeMapper.description(95))) {
            throw new AssertionError("WMO code 95 should map to Thunderstorm.");
        }
        System.out.println("WeatherAdvisorSelfTest: all checks passed. Pleasant=" + pleasantScore + ", stormy=" + stormyScore);
    }
}
