# 10-Minute Live Demo Script

**Project:** Weather Explorer — Consuming RESTful Web Service APIs  
**Team:** يزن جفال (Yazan Jaffal — 1211410), عمر دعيباس (Omar D'aybas — 1210243)

| Time | Presenter action | What to explain |
|---|---|---|
| 0:00–0:40 | Introduce the project and team | We consume an existing RESTful weather service rather than building the provider ourselves. |
| 0:40–1:30 | Open Open-Meteo website/docs | Identify Open-Meteo as provider; explain Geocoding and Forecast functionality. |
| 1:30–2:20 | Show API hosts and paths | Geocoding root + `/v1/search`; Forecast root + `/v1/forecast`. A host is not the same as the resource path. |
| 2:20–3:40 | Run the Geocoding GET request in Postman | Explain `name`, `count`, `language`, `format`; show the JSON `results` array and coordinates. |
| 3:40–5:10 | Run the Forecast GET request in Postman | Explain `latitude`, `longitude`, `current`, `hourly`, `daily`, `timezone`, units, and `forecast_days`; inspect JSON. |
| 5:10–5:45 | Explain REST and representations | Both requests use GET; data is represented as JSON. Run request 3 to show the same forecast as CSV using format=csv; mention XLSX and geocoding Protobuf; do not claim XML. |
| 5:45–6:30 | Launch Weather Explorer | Explain Java Swing UI, Java HttpClient, Gson, and how Geocoding results feed coordinates into Forecast. |
| 6:30–7:30 | Search for Ramallah | Show current weather, humidity, wind, feels-like temperature, and seven-day forecast. |
| 7:30–8:20 | Open hourly forecast and raw JSON tabs | Connect visible fields to the API's `hourly` array and raw JSON response. |
| 8:20–9:20 | Compare Ramallah with Jerusalem | Present the real scenario: choose a city/day for an outdoor trip using rain probability, wind, temperature, and weather condition. Explain that the score is our own heuristic. |
| 9:20–9:50 | Export CSV and show API details | Demonstrate a practical output and the resource URL/method/query parameters tab. |
| 9:50–10:00 | Close | Summarize how the project consumes and presents an existing RESTful API. |

## Suggested real-world scenario

A student group is planning an outdoor visit. They search for Ramallah and Jerusalem, compare current conditions and the next seven days, then choose a more suitable city/day. The app's score is a transparent planning aid, not an official weather warning.

## Presenter handoff suggestion

- **Yazan:** provider, REST endpoints, Postman requests, resource URLs, HTTP GET, query parameters, JSON.
- **Omar:** Java client architecture, UI, forecast display, city comparison, and CSV export.

Both students should be ready to explain the entire flow and answer questions.
