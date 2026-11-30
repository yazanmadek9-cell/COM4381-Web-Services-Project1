# UI layout and readability fixes

This revision improves the application on laptop displays with limited vertical space:

- Overview, hourly forecast, and city-comparison tabs now scroll vertically when their contents exceed the available window height.
- The seven-day forecast table reserves enough height to display its rows instead of collapsing in a short window.
- Tab labels receive explicit foreground/background colors.
- The application uses a cross-platform Swing look and feel so custom button, tab, and combo-box colors remain readable on Windows.
- If the API ever returns no daily forecast values, the overview shows an explanatory message instead of an empty table.

No API endpoints, request parameters, data models, or student IDs were changed.
