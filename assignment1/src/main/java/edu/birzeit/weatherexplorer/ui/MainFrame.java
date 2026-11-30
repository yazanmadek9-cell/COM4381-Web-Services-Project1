package edu.birzeit.weatherexplorer.ui;

import com.google.gson.GsonBuilder;
import edu.birzeit.weatherexplorer.api.OpenMeteoClient;
import edu.birzeit.weatherexplorer.model.DailyForecast;
import edu.birzeit.weatherexplorer.model.HourlyForecast;
import edu.birzeit.weatherexplorer.model.Location;
import edu.birzeit.weatherexplorer.model.WeatherForecast;
import edu.birzeit.weatherexplorer.service.WeatherAdvisor;
import edu.birzeit.weatherexplorer.util.CsvExporter;
import edu.birzeit.weatherexplorer.util.WeatherCodeMapper;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;

/** Main Swing interface for the Weather Explorer desktop client. */
@SuppressWarnings({"serial", "this-escape"})
public class MainFrame extends JFrame {
    private final OpenMeteoClient api = new OpenMeteoClient();
    private final JTextField cityField = new JTextField("Ramallah", 18);
    private final JTextField compareField = new JTextField(14);
    private final JComboBox<String> unitBox = new JComboBox<>(new String[]{"Celsius (°C)", "Fahrenheit (°F)"});
    private final JButton searchButton = primaryButton("Search city");
    private final JButton compareButton = secondaryButton("Compare city");
    private final JLabel statusLabel = new JLabel("Ready — searching for Ramallah...");

    private final JTabbedPane tabs = new JTabbedPane();
    private final JPanel overviewPanel = new JPanel(new BorderLayout(14, 14));
    private final JPanel hourlyPanel = new JPanel(new BorderLayout(10, 10));
    private final JPanel comparePanel = new JPanel(new BorderLayout(10, 10));
    private final JTextArea apiDetailsArea = textArea();
    private final JTextArea rawJsonArea = textArea();

    private WeatherForecast currentForecast;
    private final List<WeatherForecast> comparisonForecasts = new ArrayList<>();
    private boolean loading;

    public MainFrame() {
        super("Weather Explorer | Birzeit University");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 720));
        setSize(1280, 850);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 0));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
        refreshEmptyStates();
        searchCity("Ramallah", false);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 12));
        header.setBackground(Theme.BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 14, 22));

        JPanel branding = new JPanel(new BorderLayout(2, 2));
        branding.setOpaque(false);
        JLabel title = new JLabel("WEATHER EXPLORER");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Weather intelligence for smarter outdoor plans");
        subtitle.setFont(Theme.SMALL);
        subtitle.setForeground(Theme.MUTED);
        branding.add(title, BorderLayout.NORTH);
        branding.add(subtitle, BorderLayout.SOUTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        Theme.styleField(cityField);
        cityField.setPreferredSize(new Dimension(190, 38));
        Theme.styleField(compareField);
        compareField.setPreferredSize(new Dimension(150, 38));
        unitBox.setFont(Theme.BODY);
        unitBox.setBackground(Theme.SURFACE_LIGHT);
        unitBox.setForeground(Theme.TEXT);
        unitBox.setOpaque(true);
        unitBox.setFocusable(false);
        controls.add(cityField);
        controls.add(searchButton);
        controls.add(unitBox);
        JLabel compareLabel = new JLabel("Compare:");
        compareLabel.setForeground(Theme.MUTED);
        controls.add(compareLabel);
        controls.add(compareField);
        controls.add(compareButton);

        searchButton.addActionListener(this::onSearch);
        cityField.addActionListener(this::onSearch);
        compareButton.addActionListener(this::onCompare);
        compareField.addActionListener(this::onCompare);
        unitBox.addActionListener(event -> {
            if (currentForecast != null && !loading) {
                refreshAllForecastsForUnit();
            }
        });

        header.add(branding, BorderLayout.NORTH);
        header.add(controls, BorderLayout.SOUTH);
        return header;
    }

    private JTabbedPane buildTabs() {
        tabs.setFont(Theme.BODY_BOLD);
        tabs.setBackground(Theme.BACKGROUND);
        tabs.setForeground(Theme.TEXT);
        tabs.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        tabs.setOpaque(true);
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.addTab("Overview", wrap(overviewPanel));
        tabs.addTab("Hourly forecast", wrap(hourlyPanel));
        tabs.addTab("City comparison", wrap(comparePanel));
        tabs.addTab("REST API details", buildApiDetailsTab());
        tabs.addTab("Raw JSON response", buildRawJsonTab());
        for (int i = 0; i < tabs.getTabCount(); i++) {
            tabs.setBackgroundAt(i, Theme.SURFACE_LIGHT);
            tabs.setForegroundAt(i, Theme.TEXT);
        }
        return tabs;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        statusLabel.setFont(Theme.SMALL);
        statusLabel.setForeground(Theme.MUTED);
        bar.add(statusLabel, BorderLayout.WEST);
        JLabel credit = new JLabel("Data: Open-Meteo  •  Academic non-commercial project");
        credit.setFont(Theme.SMALL);
        credit.setForeground(Theme.MUTED);
        bar.add(credit, BorderLayout.EAST);
        return bar;
    }

    private JScrollPane buildApiDetailsTab() {
        apiDetailsArea.setEditable(false);
        apiDetailsArea.setText(apiDetailsText(null));
        JScrollPane scroll = new JScrollPane(apiDetailsArea);
        styleScroll(scroll);
        return scroll;
    }

    private JScrollPane buildRawJsonTab() {
        rawJsonArea.setEditable(false);
        rawJsonArea.setText("Search for a city to view the raw JSON response returned by the Forecast API.");
        JScrollPane scroll = new JScrollPane(rawJsonArea);
        styleScroll(scroll);
        return scroll;
    }

    private void onSearch(ActionEvent event) {
        searchCity(cityField.getText(), false);
    }

    private void onCompare(ActionEvent event) {
        searchCity(compareField.getText(), true);
    }

    private void searchCity(String term, boolean comparisonMode) {
        if (term == null || term.isBlank()) {
            showMessage("Enter a city name before searching.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        setLoading(true, "Searching locations with the Geocoding API...");
        new SwingWorker<List<Location>, Void>() {
            @Override protected List<Location> doInBackground() throws Exception {
                return api.searchLocations(term);
            }
            @Override protected void done() {
                try {
                    List<Location> results = get();
                    if (results.isEmpty()) {
                        showMessage("No matching location was found. Try a city name with its country, for example: Paris, France.", JOptionPane.INFORMATION_MESSAGE);
                        setLoading(false, "No locations found.");
                        return;
                    }
                    Location chosen = chooseLocation(results);
                    if (chosen == null) {
                        setLoading(false, "Search cancelled.");
                        return;
                    }
                    fetchForecast(chosen, comparisonMode);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("The search was interrupted.");
                    setLoading(false, "Search interrupted.");
                } catch (ExecutionException exception) {
                    showError(readableError(exception.getCause()));
                    setLoading(false, "Location search failed.");
                }
            }
        }.execute();
    }

    private Location chooseLocation(List<Location> results) {
        if (results.size() == 1) return results.get(0);
        JList<Location> list = new JList<>(results.toArray(Location[]::new));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setSelectedIndex(0);
        list.setBackground(Theme.SURFACE);
        list.setForeground(Theme.TEXT);
        list.setFont(Theme.BODY);
        JScrollPane pane = new JScrollPane(list);
        pane.setPreferredSize(new Dimension(420, 190));
        int answer = JOptionPane.showConfirmDialog(this, pane,
                "Choose the correct location", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return answer == JOptionPane.OK_OPTION ? list.getSelectedValue() : null;
    }

    private void refreshAllForecastsForUnit() {
        List<Location> locations = comparisonForecasts.stream().map(WeatherForecast::location).toList();
        if (locations.isEmpty() && currentForecast != null) locations = List.of(currentForecast.location());
        final List<Location> locationsToRefresh = locations;
        final Location primaryLocation = currentForecast.location();
        final boolean fahrenheit = unitBox.getSelectedIndex() == 1;
        setLoading(true, "Refreshing all compared cities with the selected temperature unit...");
        new SwingWorker<List<WeatherForecast>, Void>() {
            @Override protected List<WeatherForecast> doInBackground() throws Exception {
                List<WeatherForecast> refreshed = new ArrayList<>();
                for (Location location : locationsToRefresh) {
                    refreshed.add(api.getForecast(location, fahrenheit));
                }
                return refreshed;
            }
            @Override protected void done() {
                try {
                    List<WeatherForecast> refreshed = get();
                    comparisonForecasts.clear();
                    comparisonForecasts.addAll(refreshed);
                    currentForecast = refreshed.stream()
                            .filter(item -> sameLocation(item.location(), primaryLocation))
                            .findFirst().orElse(refreshed.isEmpty() ? null : refreshed.get(0));
                    refreshOverview();
                    refreshHourly();
                    refreshCompare();
                    refreshApiDetails();
                    if (currentForecast != null) {
                        rawJsonArea.setText(new GsonBuilder().setPrettyPrinting().create().toJson(currentForecast.rawJson()));
                        statusLabel.setText("All compared cities refreshed using " + currentForecast.temperatureUnit());
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("The unit-change refresh was interrupted.");
                    statusLabel.setText("Refresh interrupted.");
                } catch (ExecutionException exception) {
                    showError(readableError(exception.getCause()));
                    statusLabel.setText("Could not refresh all compared cities.");
                } finally {
                    setLoading(false, statusLabel.getText());
                }
            }
        }.execute();
    }

    private void fetchForecast(Location location, boolean comparisonMode) {
        setLoading(true, "Loading current conditions and seven-day forecast...");
        boolean fahrenheit = unitBox.getSelectedIndex() == 1;
        new SwingWorker<WeatherForecast, Void>() {
            @Override protected WeatherForecast doInBackground() throws Exception {
                return api.getForecast(location, fahrenheit);
            }
            @Override protected void done() {
                try {
                    WeatherForecast forecast = get();
                    if (comparisonMode) {
                        comparisonForecasts.removeIf(item -> sameLocation(item.location(), forecast.location()));
                        comparisonForecasts.add(forecast);
                        if (currentForecast != null && comparisonForecasts.stream().noneMatch(item -> sameLocation(item.location(), currentForecast.location()))) {
                            comparisonForecasts.add(0, currentForecast);
                        }
                        refreshCompare();
                        tabs.setSelectedIndex(2);
                        statusLabel.setText("Comparison data loaded for " + location.displayName());
                    } else {
                        currentForecast = forecast;
                        comparisonForecasts.clear();
                        comparisonForecasts.add(forecast);
                        refreshOverview();
                        refreshHourly();
                        refreshCompare();
                        refreshApiDetails();
                        rawJsonArea.setText(new GsonBuilder().setPrettyPrinting().create().toJson(forecast.rawJson()));
                        tabs.setSelectedIndex(0);
                        statusLabel.setText("Updated: " + location.displayName() + "  •  " + forecast.timezone());
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("The forecast request was interrupted.");
                    statusLabel.setText("Forecast request interrupted.");
                } catch (ExecutionException exception) {
                    showError(readableError(exception.getCause()));
                    statusLabel.setText("Could not load forecast.");
                } finally {
                    setLoading(false, statusLabel.getText());
                }
            }
        }.execute();
    }

    private void refreshOverview() {
        overviewPanel.removeAll();
        if (currentForecast == null) {
            overviewPanel.add(emptyLabel("Search for a city to load its weather forecast."), BorderLayout.CENTER);
            overviewPanel.revalidate();
            overviewPanel.repaint();
            return;
        }

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        content.add(buildCurrentCard(currentForecast), BorderLayout.NORTH);
        content.add(buildDailySection(currentForecast), BorderLayout.CENTER);
        content.add(buildRecommendationCard(currentForecast), BorderLayout.SOUTH);
        overviewPanel.add(content, BorderLayout.CENTER);
        overviewPanel.revalidate();
        overviewPanel.repaint();
    }

    private JPanel buildCurrentCard(WeatherForecast forecast) {
        JPanel card = cardPanel(new BorderLayout(16, 8));
        var current = forecast.current();
        JLabel city = heading(forecast.location().displayName());
        JLabel localTime = muted("Local time: " + safe(current.time()) + "  •  " + safe(forecast.timezone()));
        JPanel left = new JPanel(new BorderLayout(3, 3));
        left.setOpaque(false);
        left.add(city, BorderLayout.NORTH);
        left.add(localTime, BorderLayout.CENTER);
        JLabel icon = new JLabel(WeatherCodeMapper.icon(current.weatherCode(), current.isDay()), SwingConstants.CENTER);
        icon.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 42));
        icon.setForeground(Theme.TEXT);
        JLabel temp = new JLabel(format(current.temperature()) + forecast.temperatureUnit());
        temp.setFont(Theme.BIG);
        temp.setForeground(Theme.TEXT);
        JLabel condition = new JLabel(WeatherCodeMapper.description(current.weatherCode()));
        condition.setFont(Theme.BODY_BOLD);
        condition.setForeground(Theme.ACCENT);
        JPanel right = new JPanel(new BorderLayout(12, 0));
        right.setOpaque(false);
        JPanel tempText = new JPanel(new BorderLayout(2, 2));
        tempText.setOpaque(false);
        tempText.add(temp, BorderLayout.CENTER);
        tempText.add(condition, BorderLayout.SOUTH);
        right.add(icon, BorderLayout.WEST);
        right.add(tempText, BorderLayout.CENTER);
        card.add(left, BorderLayout.NORTH);
        card.add(right, BorderLayout.CENTER);

        JPanel stats = new JPanel(new GridLayout(1, 4, 10, 0));
        stats.setOpaque(false);
        stats.add(statCard("FEELS LIKE", format(current.feelsLike()) + forecast.temperatureUnit()));
        stats.add(statCard("HUMIDITY", format(current.humidity()) + "%"));
        stats.add(statCard("WIND", format(current.windSpeed()) + " " + forecast.windSpeedUnit()));
        stats.add(statCard("PRECIPITATION", format(current.precipitation()) + " " + forecast.precipitationUnit()));
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH);
        wrapper.add(stats, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel buildDailySection(WeatherForecast forecast) {
        JPanel section = cardPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading("7-day forecast"), BorderLayout.WEST);
        JButton export = secondaryButton("Export CSV");
        export.addActionListener(event -> exportCsv(forecast));
        top.add(export, BorderLayout.EAST);
        section.add(top, BorderLayout.NORTH);

        String[] columns = {"Date", "Condition", "Min", "Max", "Rain chance", "Max wind", "Sunrise", "Sunset"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (DailyForecast day : forecast.daily()) {
            model.addRow(new Object[]{
                    formatDate(day.date()), WeatherCodeMapper.description(day.weatherCode()),
                    format(day.minTemperature()) + forecast.temperatureUnit(),
                    format(day.maxTemperature()) + forecast.temperatureUnit(),
                    format(day.precipitationProbability()) + "%",
                    format(day.maxWindSpeed()) + " " + forecast.windSpeedUnit(),
                    formatTime(day.sunrise()), formatTime(day.sunset())
            });
        }
        JTable table = new JTable(model);
        Theme.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setPreferredScrollableViewportSize(new Dimension(1050, 7 * table.getRowHeight() + 28));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(1050, 260));
        styleScroll(scroll);
        if (forecast.daily().isEmpty()) {
            section.add(muted("The API response did not include daily forecast values."), BorderLayout.CENTER);
        } else {
            section.add(scroll, BorderLayout.CENTER);
        }
        return section;
    }

    private JPanel buildRecommendationCard(WeatherForecast forecast) {
        JPanel card = cardPanel(new BorderLayout(10, 6));
        var best = WeatherAdvisor.bestDay(forecast);
        if (best.isEmpty()) {
            card.add(heading("Outdoor activity planner"), BorderLayout.NORTH);
            card.add(muted("No daily forecast data is available."), BorderLayout.CENTER);
            return card;
        }
        DailyForecast day = best.get();
        int score = WeatherAdvisor.outdoorScore(day, forecast.temperatureUnit());
        JLabel title = heading("Outdoor activity planner");
        JLabel scoreLabel = new JLabel(score + "/100  •  " + WeatherAdvisor.rating(score));
        scoreLabel.setFont(Theme.BODY_BOLD);
        scoreLabel.setForeground(score >= 65 ? Theme.GREEN : Theme.ORANGE);
        JLabel description = new JLabel("Best forecast day: " + formatDate(day.date()) + "  —  " + WeatherAdvisor.advice(score));
        description.setFont(Theme.BODY);
        description.setForeground(Theme.TEXT);
        JLabel note = muted("Planning estimate created by this student project from rain probability, wind, temperature and WMO weather code. It is not an official Open-Meteo score or a safety warning.");
        card.add(title, BorderLayout.NORTH);
        JPanel middle = new JPanel(new BorderLayout(4, 4));
        middle.setOpaque(false);
        middle.add(scoreLabel, BorderLayout.NORTH);
        middle.add(description, BorderLayout.CENTER);
        middle.add(note, BorderLayout.SOUTH);
        card.add(middle, BorderLayout.CENTER);
        return card;
    }

    private void refreshHourly() {
        hourlyPanel.removeAll();
        if (currentForecast == null) {
            hourlyPanel.add(emptyLabel("Hourly forecast will appear after you search for a city."), BorderLayout.CENTER);
        } else {
            JPanel section = cardPanel(new BorderLayout(8, 8));
            section.add(heading("Next 24 hours"), BorderLayout.NORTH);
            String[] columns = {"Local time", "Temperature", "Condition", "Precipitation chance"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            List<HourlyForecast> nextHours = nextHours(currentForecast, 24);
            for (HourlyForecast hour : nextHours) {
                model.addRow(new Object[]{
                        formatTime(hour.time()), format(hour.temperature()) + currentForecast.temperatureUnit(),
                        WeatherCodeMapper.description(hour.weatherCode()), format(hour.precipitationProbability()) + "%"
                });
            }
            JTable table = new JTable(model);
            Theme.styleTable(table);
            JScrollPane scroll = new JScrollPane(table);
            styleScroll(scroll);
            section.add(scroll, BorderLayout.CENTER);
            hourlyPanel.add(section, BorderLayout.CENTER);
        }
        hourlyPanel.revalidate();
        hourlyPanel.repaint();
    }

    private void refreshCompare() {
        comparePanel.removeAll();
        if (comparisonForecasts.isEmpty()) {
            comparePanel.add(emptyLabel("Load a city, then use the Compare field above to add another city."), BorderLayout.CENTER);
        } else {
            JPanel section = cardPanel(new BorderLayout(8, 8));
            section.add(heading("Compare weather across cities"), BorderLayout.NORTH);
            String[] columns = {"City", "Temperature", "Condition", "Rain chance today", "Wind", "Outdoor score"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            for (WeatherForecast forecast : comparisonForecasts) {
                DailyForecast today = forecast.daily().isEmpty() ? null : forecast.daily().get(0);
                int score = WeatherAdvisor.outdoorScore(today, forecast.temperatureUnit());
                model.addRow(new Object[]{
                        forecast.location().displayName(),
                        format(forecast.current().temperature()) + forecast.temperatureUnit(),
                        WeatherCodeMapper.description(forecast.current().weatherCode()),
                        today == null ? "—" : format(today.precipitationProbability()) + "%",
                        format(forecast.current().windSpeed()) + " " + forecast.windSpeedUnit(),
                        score + "/100"
                });
            }
            JTable table = new JTable(model);
            Theme.styleTable(table);
            JScrollPane scroll = new JScrollPane(table);
            styleScroll(scroll);
            section.add(scroll, BorderLayout.CENTER);

            String winner = comparisonForecasts.stream()
                    .max(Comparator.comparingInt(f -> WeatherAdvisor.outdoorScore(f.daily().isEmpty() ? null : f.daily().get(0), f.temperatureUnit())))
                    .map(f -> f.location().displayName() + " has the highest estimated outdoor score today.")
                    .orElse("Add another city to compare.");
            JLabel note = new JLabel("Planning insight: " + winner);
            note.setForeground(Theme.GREEN);
            note.setFont(Theme.BODY_BOLD);
            section.add(note, BorderLayout.SOUTH);
            comparePanel.add(section, BorderLayout.CENTER);
        }
        comparePanel.revalidate();
        comparePanel.repaint();
    }

    private void refreshApiDetails() {
        apiDetailsArea.setText(apiDetailsText(currentForecast));
        apiDetailsArea.setCaretPosition(0);
    }

    private String apiDetailsText(WeatherForecast forecast) {
        StringBuilder text = new StringBuilder();
        text.append("OPEN-METEO REST API — REQUEST SUMMARY\n\n")
                .append("Service provider: Open-Meteo\n")
                .append("Protocol: HTTPS\n")
                .append("HTTP method: GET\n")
                .append("Request header: Accept: application/json\n")
                .append("Authentication: No API key required for non-commercial use\n\n")
                .append("1) GEOCODING RESOURCE\n")
                .append("Root URL: ").append(OpenMeteoClient.GEOCODING_ROOT).append("\n")
                .append("Path: ").append(OpenMeteoClient.GEOCODING_PATH).append("\n")
                .append("Full example: ").append(OpenMeteoClient.GEOCODING_ROOT)
                .append(OpenMeteoClient.GEOCODING_PATH).append("?name=Ramallah&count=10&language=en&format=json\n")
                .append("Query parameters: name (required), count, language, format, countryCode\n")
                .append("Purpose: converts a city/place name into coordinates, country and timezone.\n\n")
                .append("2) WEATHER FORECAST RESOURCE\n")
                .append("Root URL: ").append(OpenMeteoClient.FORECAST_ROOT).append("\n")
                .append("Path: ").append(OpenMeteoClient.FORECAST_PATH).append("\n")
                .append("Purpose: returns a forecast resource for the requested latitude and longitude.\n")
                .append("Query parameters used: latitude, longitude, current, hourly, daily, temperature_unit, wind_speed_unit, precipitation_unit, timezone, forecast_days.\n")
                .append("Representation used by this application: JSON.\n")
                .append("Open-Meteo also documents CSV and XLSX output options for weather data, while the Geocoding API additionally documents Protocol Buffers (Protobuf). This client requests JSON so Java can parse the response. XML is not listed as a supported response format for these endpoints.\n\n")
                .append("REST concepts demonstrated: resource-oriented endpoint paths, standard HTTP GET, query parameters, stateless request/response, JSON representation, and separation between the client UI and remote service.\n")
                .append("Note: the service response does not expose HATEOAS action links; do not claim that it demonstrates HATEOAS.\n");
        if (forecast != null) {
            text.append("\nLAST FORECAST REQUEST\n")
                    .append("Resource URL: ").append(forecast.requestUrl()).append("\n")
                    .append("Resolved timezone: ").append(forecast.timezone()).append("\n")
                    .append("Returned location: ").append(forecast.location().displayName()).append("\n");
        }
        return text.toString();
    }

    private List<HourlyForecast> nextHours(WeatherForecast forecast, int count) {
        List<HourlyForecast> values = forecast.hourly();
        if (values == null || values.isEmpty()) return List.of();
        String currentTime = forecast.current().time();
        int start = 0;
        if (currentTime != null) {
            for (int i = 0; i < values.size(); i++) {
                String time = values.get(i).time();
                if (time != null && time.compareTo(currentTime) >= 0) { start = i; break; }
            }
        }
        int end = Math.min(values.size(), start + count);
        return values.subList(start, end);
    }

    private void exportCsv(WeatherForecast forecast) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export seven-day forecast");
        chooser.setSelectedFile(new java.io.File("weather-forecast-" + safeFileName(forecast.location().name()) + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File selected = chooser.getSelectedFile();
        if (!selected.getName().toLowerCase().endsWith(".csv")) {
            selected = new java.io.File(selected.getParentFile(), selected.getName() + ".csv");
        }
        try {
            CsvExporter.exportDailyForecast(forecast, Path.of(selected.getAbsolutePath()));
            showMessage("CSV exported successfully:\n" + selected.getAbsolutePath(), JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException exception) {
            showError("Could not export CSV: " + exception.getMessage());
        }
    }

    private JPanel statCard(String label, String value) {
        JPanel card = cardPanel(new BorderLayout(3, 5));
        JLabel title = new JLabel(label);
        title.setFont(Theme.SMALL);
        title.setForeground(Theme.MUTED);
        JLabel data = new JLabel(value);
        data.setFont(Theme.BODY_BOLD);
        data.setForeground(Theme.TEXT);
        card.add(title, BorderLayout.NORTH);
        card.add(data, BorderLayout.CENTER);
        return card;
    }

    private JPanel cardPanel(BorderLayout layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Theme.SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(42, 57, 80)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        return panel;
    }

    private JScrollPane wrap(JPanel panel) {
        panel.setBackground(Theme.BACKGROUND);
        JScrollPane wrapper = new JScrollPane(panel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 4, 10, 4));
        wrapper.getViewport().setBackground(Theme.BACKGROUND);
        wrapper.getVerticalScrollBar().setUnitIncrement(24);
        return wrapper;
    }

    private JLabel heading(String value) {
        JLabel label = new JLabel(value);
        label.setFont(Theme.BODY_BOLD.deriveFont(16f));
        label.setForeground(Theme.TEXT);
        return label;
    }

    private JLabel muted(String value) {
        JLabel label = new JLabel(value);
        label.setFont(Theme.SMALL);
        label.setForeground(Theme.MUTED);
        return label;
    }

    private JLabel emptyLabel(String value) {
        JLabel label = new JLabel(value, SwingConstants.CENTER);
        label.setFont(Theme.BODY);
        label.setForeground(Theme.MUTED);
        return label;
    }

    private JButton primaryButton(String value) {
        JButton button = new JButton(value);
        button.setFont(Theme.BODY_BOLD);
        button.setForeground(java.awt.Color.WHITE);
        button.setBackground(Theme.ACCENT_DARK);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        return button;
    }

    private JButton secondaryButton(String value) {
        JButton button = new JButton(value);
        button.setFont(Theme.BODY_BOLD);
        button.setForeground(Theme.TEXT);
        button.setBackground(Theme.SURFACE_LIGHT);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(57, 75, 103)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return button;
    }

    private JTextArea textArea() {
        JTextArea area = new JTextArea();
        area.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 13));
        area.setForeground(Theme.TEXT);
        area.setBackground(Theme.SURFACE);
        area.setCaretColor(Theme.TEXT);
        area.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private void styleScroll(JScrollPane scroll) {
        scroll.getViewport().setBackground(Theme.SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(new java.awt.Color(42, 57, 80)));
    }

    private void refreshEmptyStates() {
        overviewPanel.setBackground(Theme.BACKGROUND);
        hourlyPanel.setBackground(Theme.BACKGROUND);
        comparePanel.setBackground(Theme.BACKGROUND);
        overviewPanel.add(emptyLabel("Loading weather data..."), BorderLayout.CENTER);
        hourlyPanel.add(emptyLabel("Hourly forecast will appear here."), BorderLayout.CENTER);
        comparePanel.add(emptyLabel("City comparison will appear here."), BorderLayout.CENTER);
    }

    private void setLoading(boolean value, String message) {
        loading = value;
        searchButton.setEnabled(!value);
        compareButton.setEnabled(!value);
        cityField.setEnabled(!value);
        compareField.setEnabled(!value);
        unitBox.setEnabled(!value);
        if (message != null) statusLabel.setText(message);
    }

    private void showMessage(String message, int type) {
        JOptionPane.showMessageDialog(this, message, "Weather Explorer", type);
    }

    private void showError(String message) {
        showMessage(message, JOptionPane.ERROR_MESSAGE);
    }

    private String readableError(Throwable throwable) {
        if (throwable == null) return "An unexpected error occurred.";
        if (throwable instanceof java.net.UnknownHostException) {
            return "Cannot reach Open-Meteo. Check your internet connection and try again.";
        }
        if (throwable instanceof java.net.http.HttpTimeoutException) {
            return "The request timed out. Please try again.";
        }
        String message = throwable.getMessage();
        return message == null || message.isBlank() ? throwable.getClass().getSimpleName() : message;
    }

    private boolean sameLocation(Location first, Location second) {
        return Math.abs(first.latitude() - second.latitude()) < 0.0001
                && Math.abs(first.longitude() - second.longitude()) < 0.0001;
    }

    private String format(Object value) {
        if (value == null) return "—";
        if (value instanceof Number number) {
            double d = number.doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) return "—";
            return String.format(java.util.Locale.US, "%.1f", d).replaceAll("\\.0$", "");
        }
        return value.toString();
    }

    private String formatDate(String value) {
        if (value == null || value.isBlank()) return "—";
        try {
            LocalDate date = LocalDate.parse(value);
            return date.format(DateTimeFormatter.ofPattern("EEE, dd MMM"));
        } catch (RuntimeException ignored) { return value; }
    }

    private String formatTime(String value) {
        if (value == null) return "—";
        return value.length() >= 16 ? value.substring(11, 16) : value;
    }

    private String safe(String value) { return value == null || value.isBlank() ? "—" : value; }

    private String safeFileName(String value) {
        if (value == null || value.isBlank()) return "city";
        return value.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
