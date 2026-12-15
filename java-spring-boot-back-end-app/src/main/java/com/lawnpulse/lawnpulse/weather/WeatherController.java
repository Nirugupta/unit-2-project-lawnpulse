package com.lawnpulse.lawnpulse.weather;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing weather forecast endpoints under "/api/weather".
 * Allows the React frontend (e.g., HomeDashboard) to fetch current weather conditions,
 * multi-day forecasts, and lawn-care tips based on an optional location query parameter.
 */
@RestController
@RequestMapping("/api/weather")
@CrossOrigin(origins = "*") // Permits cross-origin requests from the React dev server
public class WeatherController {

    private final WeatherService weatherService;

    // Constructor-based dependency injection of WeatherService
    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /**
     * Handles HTTP GET requests to "/api/weather" (e.g., "/api/weather?location=63368").
     * If no location parameter is provided, WeatherService falls back to a default location.
     */
    @GetMapping
    public WeatherResponse getWeather(
            @RequestParam(required = false) String location
    ) {
        return weatherService.getWeather(location);
    }
}