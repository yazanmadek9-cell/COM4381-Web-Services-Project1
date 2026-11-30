# Postman Demo Guide

A ready-to-import collection is included at `postman/Open-Meteo.postman_collection.json`.

## Import

1. Open Postman.
2. Select **Import**.
3. Choose `Open-Meteo.postman_collection.json`.
4. Open the imported **Open-Meteo — Weather Explorer** collection.

## Request 1 — Search for Ramallah

- Method: `GET`
- Root URL: `https://geocoding-api.open-meteo.com`
- Path: `/v1/search`
- URL:

```text
https://geocoding-api.open-meteo.com/v1/search?name=Ramallah&count=10&language=en&format=json
```

Explain the query parameters:

- `name=Ramallah`: the requested place.
- `count=10`: maximum number of matching locations.
- `language=en`: prefer English location names.
- `format=json`: request the JSON representation.

Show the response's `results` array. Point out `name`, `country`, `latitude`, `longitude`, and `timezone`.

The collection's test script stores the first result's coordinates as collection variables `latitude` and `longitude`.

## Request 2 — Seven-day weather forecast

- Method: `GET`
- Root URL: `https://api.open-meteo.com`
- Path: `/v1/forecast`
- The collection uses `{{latitude}}` and `{{longitude}}` from Request 1.

Important query parameters:

- `current`: current conditions to return.
- `hourly`: hourly values to return.
- `daily`: daily aggregates to return.
- `temperature_unit`: Celsius or Fahrenheit.
- `wind_speed_unit`: km/h.
- `precipitation_unit`: mm.
- `timezone=auto`: use the location's time zone.
- `forecast_days=7`: seven forecast days.

Show the response's `current`, `hourly`, `daily`, and unit objects. Explain that the response is JSON and that the application parses the same structure using Gson.

## Request 3 — The same forecast in CSV

Run request 3 after requests 1 and 2. It uses the same coordinates and weather variables as request 2, adds `format=csv` and requests `Accept: text/csv`. Show the status, response headers and CSV body; if Postman offers a download, use Send and Download and open the file. The `format` query parameter selects the format; do not assume Accept alone negotiates the format. This is a server response, distinct from the application's local Export CSV feature.

## What to say about REST

- The **host/root URL** identifies the service provider's API host.
- The **path** identifies the resource endpoint.
- `GET` is the HTTP method used to retrieve data.
- Query parameters specify which city or coordinates and which weather variables are requested.
- The response body is a JSON representation of the requested resource.
- Each request contains its own inputs; no server-side user session is needed for these lookups.

Do not claim that these endpoints return XML or expose HATEOAS links. Open-Meteo's documentation lists other data encodings/exports (CSV/XLSX for weather data and Protobuf for Geocoding), but the Java client uses JSON; the Postman demo also requests CSV directly.
