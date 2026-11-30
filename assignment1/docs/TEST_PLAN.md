# Manual Test Plan

Run these checks on a computer with internet access before the class demo. Record the actual result and date; do not mark a test passed without running it.

| ID | Test | Expected result |
|---|---|---|
| T01 | Launch with Java 17+ | Main window opens without an exception. |
| T02 | Initial Ramallah lookup | Geocoding returns matching places and forecast loads. |
| T03 | Search `Berlin` | A location can be selected and current/daily/hourly data appear. |
| T04 | Search a name with multiple matches | A location chooser appears; chosen result is used. |
| T05 | Search an unknown city string | Friendly no-results message; app remains open. |
| T06 | Submit blank city field | Validation message; no API request is sent. |
| T07 | Switch Celsius to Fahrenheit | Forecast refreshes and displayed temperatures use °F. |
| T08 | Open hourly tab | Up to the next 24 hourly entries are displayed. |
| T09 | Open city comparison and add second city | Both cities appear with comparable values and a planning insight. |
| T10 | Add the same city again | Existing comparison entry is replaced, not duplicated. |
| T11 | Export CSV | User chooses a location; CSV is written and opens in spreadsheet software. |
| T12 | Open REST API details tab | Both root URLs, paths, methods, parameters and representation notes are shown. |
| T13 | Open raw JSON tab | The actual last forecast JSON response is visible. |
| T14 | Disconnect internet and search | A readable network error appears; app remains responsive. |
| T15 | Restore internet and retry | Requests can succeed again. |
| T16 | Run Postman Geocoding request | HTTP 200 and a JSON `results` array for a known city. |
| T17 | Run Postman Forecast request | HTTP 200 and JSON current/hourly/daily objects. |
| T19 | Run Postman CSV request | HTTP 200 and CSV weather columns. |
| T20 | Switch units for the same forecast | Outdoor score should be unchanged apart from possible rounding or updated forecast data. |
| T18 | Review GitHub folder structure | All source files are under `assignment1/`; README and docs are present. |

## Static checks performed during preparation

- The project uses Java 17 APIs only (Swing and `java.net.http.HttpClient`).
- The Forecast request includes `timezone=auto` because the provider requires a timezone when daily variables are requested.
- The request variable names are taken from the Open-Meteo documentation.
- JSON fields are treated as potentially absent/null where practical.
- The UI performs HTTP work in `SwingWorker` so the Swing event-dispatch thread is not blocked.

**Important:** A live API request and Maven build still need to be run on the team's computer before submission. This preparation environment does not have Maven or outbound internet access, so those two runtime checks cannot be truthfully marked as passed here.
