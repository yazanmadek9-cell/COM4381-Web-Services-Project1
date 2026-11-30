# Project 1 — Requirement-by-Requirement Checklist

This checklist maps the lecturer's assignment sheet to the implementation and the live demo.

| Assignment requirement | Planned evidence | Status |
|---|---|---|
| Select an existing RESTful API | Open-Meteo Geocoding + Weather Forecast APIs | Selected |
| Identify the service provider | Open-Meteo website and documentation | Prepared |
| Explain basic service functionality | Geocoding converts place names to coordinates; Forecast returns weather data | Prepared |
| Access service through REST client | Import the Postman collection and send the three GET requests | Prepared; live run required |
| Explain resource representation | Place-search resource and weather-forecast resource | Prepared |
| Explain root resource URL and paths | Show both host/root URLs and `/v1/search`, `/v1/forecast` | Prepared |
| Show HTTP action | GET for both requests | Prepared |
| Explain response representation and flexibility | JSON used by app; Postman request 3 demonstrates CSV directly; docs also list XLSX and Protobuf; no XML claim | Prepared |
| Explain query parameters | Demonstrate `name`, `count`, `latitude`, `longitude`, `current`, `hourly`, `daily`, `timezone`, units, `forecast_days` | Prepared |
| Show a real useful scenario | Compare Ramallah and Jerusalem to choose a more suitable outdoor-planning day | Implemented in app; live demo required |
| Consume API from client code | Java 17 `HttpClient` + Gson | Implemented |
| Retrieve and present data in user-friendly interface | Swing dashboard, current weather, 7-day and hourly forecast | Implemented |
| Group size 2 or 3 | Two members listed in README | Confirmed |
| Specify selected API and team members to lecturer | See `TEAM_SUBMISSION_MESSAGE.md` | Draft prepared; team must send |
| Presentation / screenshots / live demo | 10-minute speaking script and slide outline in docs | Prepared |
| Put code in folder named `assignment1` | This project root folder | Satisfied |
| Include README with names and IDs | `README.md` | Satisfied |
| README describes project and API | `README.md` | Satisfied |
| README gives run instructions | `README.md` | Satisfied |
| Upload code to GitHub repository | To be done after local run and review | Pending |
| Email repository link to lecturer | To be done after GitHub upload | Pending |

## Final gate before submission

- [ ] Both team members run the project on a computer with JDK 17+ and Maven.
- [ ] Search for at least three cities successfully.
- [ ] Verify current, hourly, and seven-day forecast values appear.
- [ ] Verify Celsius and Fahrenheit refresh correctly.
- [ ] Verify city comparison works for at least two cities.
- [ ] Verify CSV export opens correctly in Excel/LibreOffice.
- [ ] Test empty search, unknown city, and internet-offline behavior.
- [ ] Import and run all three requests in Postman.
- [ ] Rehearse the 10-minute demo with the actual API responses.
- [ ] Confirm the final GitHub repository has `assignment1/` and the README.
- [ ] Email the final repository URL to the lecturer.
