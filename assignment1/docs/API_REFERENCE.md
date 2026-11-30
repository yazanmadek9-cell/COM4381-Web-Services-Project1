# Open-Meteo API Reference for the Demo

## Provider

Open-Meteo — https://open-meteo.com/

The project uses two resources from the same provider:

1. Geocoding: resolve a place name into geographic coordinates.
2. Weather Forecast: retrieve current, hourly, and daily weather for those coordinates.

## A. Geocoding API

- **Root URL:** `https://geocoding-api.open-meteo.com`
- **Path:** `/v1/search`
- **Full resource URL:** `https://geocoding-api.open-meteo.com/v1/search`
- **HTTP method:** `GET`
- **Request header:** `Accept: application/json`
- **Default response representation:** JSON

Example:

```http
GET /v1/search?name=Ramallah&count=10&language=en&format=json HTTP/1.1
Host: geocoding-api.open-meteo.com
Accept: application/json
```

Query parameters:

| Parameter | Required? | Meaning |
|---|---|---|
| `name` | Yes | City/place name or postal code |
| `count` | No | Maximum number of matches (up to 100) |
| `language` | No | Preferred language for returned names |
| `format` | No | `json` by default; `protobuf` is also documented |
| `countryCode` | No | Optional ISO country-code filter |

Important response fields:

- `results`: array of matching places.
- `name`, `country`, `country_code`, `admin1`: readable location details.
- `latitude`, `longitude`: coordinates used by the Forecast API.
- `timezone`: location's time-zone identifier.

No match may result in an empty or absent `results` collection. A malformed request can return HTTP 400 with a JSON error object.

## B. Weather Forecast API

- **Root URL:** `https://api.open-meteo.com`
- **Path:** `/v1/forecast`
- **Full resource URL:** `https://api.open-meteo.com/v1/forecast`
- **HTTP method:** `GET`
- **Request header:** `Accept: application/json`
- **Representation requested by this application:** JSON

Example request (replace coordinates with the values returned by Geocoding):

```http
GET /v1/forecast?latitude=31.90&longitude=35.20&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m,is_day&hourly=temperature_2m,precipitation_probability,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset,wind_speed_10m_max&temperature_unit=celsius&wind_speed_unit=kmh&precipitation_unit=mm&timezone=auto&forecast_days=7 HTTP/1.1
Host: api.open-meteo.com
Accept: application/json
```

Query parameters used by the application:

| Parameter | Purpose |
|---|---|
| `latitude`, `longitude` | Required geographic coordinates |
| `current` | Current temperature, humidity, apparent temperature, precipitation, WMO code, wind speed, day/night |
| `hourly` | Hourly temperature, precipitation probability, WMO code |
| `daily` | Daily weather code, min/max temperature, max precipitation probability, sunrise/sunset, max wind speed |
| `temperature_unit` | `celsius` or `fahrenheit` |
| `wind_speed_unit` | `kmh` in this project |
| `precipitation_unit` | `mm` in this project |
| `timezone` | `auto` resolves the local time zone from the coordinates |
| `forecast_days` | `7` for this project; provider documents up to 16 days |

When `daily` variables are requested, the API documentation requires a `timezone` parameter. This project sets `timezone=auto`.

Important response structure:

```json
{
  "latitude": 31.9,
  "longitude": 35.2,
  "timezone": "...",
  "current": {
    "time": "...",
    "temperature_2m": 0,
    "relative_humidity_2m": 0,
    "apparent_temperature": 0,
    "precipitation": 0,
    "weather_code": 0,
    "wind_speed_10m": 0,
    "is_day": 1
  },
  "hourly": {
    "time": ["..."],
    "temperature_2m": [0],
    "precipitation_probability": [0],
    "weather_code": [0]
  },
  "daily": {
    "time": ["..."],
    "temperature_2m_min": [0],
    "temperature_2m_max": [0],
    "precipitation_probability_max": [0],
    "weather_code": [0]
  }
}
```

The numeric values above are placeholders to illustrate the response structure, not live weather readings.

## Representation flexibility

- The Weather Forecast API returns JSON by default and the Open-Meteo feature documentation also lists CSV and XLSX output options for weather data.
- The Geocoding API documents JSON by default and Protocol Buffers as an alternative encoding.
- The selected endpoints do not document XML as an output format. Do not claim XML support in the demo.
- This Java client requests JSON because it is directly parsed into Java objects using Gson.
- The app's **Export CSV** feature writes the already-received seven-day forecast to a local CSV file. This is a client-side export, separate from the API's response.

## REST mapping to the course

| Course concept | How this project demonstrates it |
|---|---|
| Resource | Place search resource and forecast resource |
| URI / URL | Host/root URL plus `/v1/search` or `/v1/forecast` path |
| HTTP method | GET for both resources |
| Query parameters | City name, coordinates, weather variables, units, timezone, forecast days |
| Representation | JSON response parsed by Gson |
| Stateless | Every request carries the search term or coordinates and requested variables |
| Client–server | Java client sends requests; Open-Meteo server returns data |
| Uniform interface | Standard HTTP GET and standard response codes |

The project does not demonstrate HATEOAS because the selected response objects do not include next-action links. Do not say that every one of REST's six constraints is fully demonstrated.
