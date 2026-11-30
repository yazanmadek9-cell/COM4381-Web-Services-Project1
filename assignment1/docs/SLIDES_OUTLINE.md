# Presentation Slide Outline (10 Minutes)

Keep the deck concise. The live Postman and application demonstration is the main evidence.

1. **Title** — Weather Explorer; COM4381; group members and IDs.
2. **Problem and scenario** — compare two cities to plan an outdoor visit.
3. **Service provider** — Open-Meteo; Geocoding API and Weather Forecast API.
4. **REST resource URLs** — hosts, `/v1/search`, `/v1/forecast`, HTTP GET.
5. **Geocoding request** — query parameters and example JSON result.
6. **Forecast request** — current/hourly/daily parameters and JSON response.
7. **REST principles demonstrated** — resources, uniform GET interface, query parameters, JSON representation, stateless request/response, client–server separation; clearly note HATEOAS is not shown.
8. **Java client architecture** — Swing UI → OpenMeteoClient (HttpClient) → Open-Meteo → JSON → Gson/model objects → UI.
9. **Application demo** — current conditions, 7-day forecast, hourly forecast, comparison.
10. **Conclusion** — what the API provides, what the client adds, and the practical value of the project.
