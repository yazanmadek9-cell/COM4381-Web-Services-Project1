# Weather Explorer — COM4381 Web Services Technologies

**Project 1: Consuming RESTful Web Service APIs**  
**Birzeit University · 1st Semester 2026/2027**

## Team members

| Name | Student ID |
|---|---:|
| يزن جفال (Yazan Jaffal) | 1211410 |
| عمر دعيباس (Omar D'aybas) | 1210243 |

## Project description

Weather Explorer is a Java desktop client that consumes the **Open-Meteo REST APIs**. A user searches for a city, the application resolves the city to geographic coordinates through the Geocoding API, and then requests current conditions, hourly data, and a seven-day forecast through the Weather Forecast API.

The application presents the response in a user-friendly interface and supports:

- City search with multiple matching-location choices.
- Current temperature, apparent temperature, humidity, precipitation, wind speed, and weather condition.
- Seven-day forecast with minimum/maximum temperatures, precipitation probability, and maximum wind speed.
- Next 24 hours of hourly forecast.
- Comparison of multiple cities.
- A transparent, project-created outdoor-planning score to help compare forecast days/cities.
- Export of the displayed seven-day forecast to a local CSV file.
- Inspection of the request URL and raw JSON response.
- Celsius/Fahrenheit selection.

The score calculation normalizes Fahrenheit to Celsius before applying its thresholds. The outdoor-planning score is a simple educational heuristic created by this project. It is **not** an official Open-Meteo field, meteorological warning, or safety guarantee.

## Selected service provider and APIs

**Provider:** Open-Meteo  
**Website:** https://open-meteo.com/  
**Documentation:** https://open-meteo.com/en/docs  
**Geocoding documentation:** https://open-meteo.com/en/docs/geocoding-api

### API resources

| API | Root URL | Resource path | HTTP method |
|---|---|---|---|
| Geocoding API | `https://geocoding-api.open-meteo.com` | `/v1/search` | GET |
| Weather Forecast API | `https://api.open-meteo.com` | `/v1/forecast` | GET |

The Geocoding API resolves a city/place name to latitude, longitude, country, and timezone. The Forecast API uses the coordinates to return current, hourly, and daily weather data.

For non-commercial use, Open-Meteo documents access without an API key. This student project is intended for academic, non-commercial use. Review the provider's current terms before using the service commercially.

## Technologies

- Java 17+
- Java Swing for the desktop user interface
- Java `HttpClient` for HTTP requests
- Gson 2.11.0 for JSON parsing and pretty-printing
- Maven for dependency management and packaging
- Open-Meteo Geocoding API and Weather Forecast API

## Requirements

- JDK 17 or newer
- Apache Maven 3.9 or newer
- Internet connection
- Windows, macOS, or Linux desktop with a graphical environment

## Run the project

Open a terminal in the `assignment1` folder.

### Option A — Run from source with Maven

```bash
mvn clean compile exec:java
```

### Option B — Build an executable JAR

```bash
mvn clean package
java -jar target/weather-explorer.jar
```

The Maven Shade Plugin packages Gson into the JAR. The application still needs an internet connection to call Open-Meteo.

### IntelliJ IDEA

1. Install JDK 17 or newer.
2. Open IntelliJ IDEA and choose **Open**.
3. Select the `assignment1` folder (the folder containing `pom.xml`).
4. Allow IntelliJ to import the Maven project and download Gson.
5. Open `src/main/java/edu/birzeit/weatherexplorer/Main.java`.
6. Run `Main`.

## API request examples

### 1. Search for a city

```http
GET https://geocoding-api.open-meteo.com/v1/search?name=Ramallah&count=10&language=en&format=json
Accept: application/json
```

Copy the `latitude` and `longitude` of the intended result.

### 2. Request a seven-day forecast

Replace the coordinate values with those returned by the Geocoding API.

```http
GET https://api.open-meteo.com/v1/forecast?latitude=31.90&longitude=35.20&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m,is_day&hourly=temperature_2m,precipitation_probability,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset,wind_speed_10m_max&temperature_unit=celsius&wind_speed_unit=kmh&precipitation_unit=mm&timezone=auto&forecast_days=7
Accept: application/json
```

The coordinate values above are illustrative only. Use the exact coordinates returned for the selected city.

## Project structure

```text
assignment1/
├── docs/
│   ├── API_REFERENCE.md
│   ├── DEMO_SCRIPT.md
│   ├── POSTMAN_GUIDE.md
│   ├── PROJECT_REQUIREMENTS.md
│   ├── SLIDES_OUTLINE.md
│   └── TEST_PLAN.md
├── postman/
│   └── Open-Meteo.postman_collection.json
├── src/
│   ├── main/java/edu/birzeit/weatherexplorer/
│   │   ├── Main.java
│   │   ├── api/
│   │   ├── model/
│   │   ├── service/
│   │   ├── ui/
│   │   └── util/
│   └── test/
├── .gitignore
├── pom.xml
└── README.md
```

## REST concepts demonstrated

- **Resource-oriented URLs:** `/v1/search` and `/v1/forecast` identify the API resources.
- **Uniform interface:** both requests use the standard HTTP `GET` method.
- **Query parameters:** the client sends the city name, coordinates, requested weather variables, units, timezone, and forecast length in the URL query.
- **Representations:** the application requests JSON using `Accept: application/json` and parses the returned representation. Open-Meteo also documents CSV and XLSX output options for weather data; the Geocoding API documents JSON and Protocol Buffers. XML is not listed as a response format for these selected endpoints.
- **Stateless request/response:** each request contains the information needed to perform the lookup; the client does not depend on a server-side conversational session.
- **Client–server separation:** the Java UI is separate from the remote API and its weather data processing.

The selected service does not expose HATEOAS action links in the responses used here. The project therefore does not claim to demonstrate HATEOAS or every REST constraint.

## Error handling

The client handles:

- Empty city input and no matching locations.
- HTTP 4xx and 5xx responses, including API error reasons where supplied.
- HTTP 429 rate limiting with a retry-later message.
- Network and timeout failures.
- Missing or null weather fields without crashing the interface.
- JSON parsing errors.

## Attribution

Weather data and API access are provided by **Open-Meteo**. Geocoding location data is based on **GeoNames**. See the provider documentation and terms:

- https://open-meteo.com/en/docs
- https://open-meteo.com/en/docs/geocoding-api
- https://open-meteo.com/en/features

## Academic integrity / demonstration note

The team should understand the code and be able to explain the API requests, HTTP method, resource paths, query parameters, JSON response structure, parsing, and user interface during the live demonstration.
