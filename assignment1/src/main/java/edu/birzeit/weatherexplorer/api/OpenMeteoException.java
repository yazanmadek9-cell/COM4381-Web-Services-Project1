package edu.birzeit.weatherexplorer.api;

import java.io.IOException;

/** A readable error raised when an Open-Meteo request fails. */
public class OpenMeteoException extends IOException {
    private static final long serialVersionUID = 1L;
    private final int statusCode;

    public OpenMeteoException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
