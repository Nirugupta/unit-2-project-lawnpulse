package com.lawnpulse.lawnpulse.weather;

import java.util.ArrayList;
import java.util.List;

/**
 * Outbound DTO returned by GET /api/weather.
 * Bundles current weather conditions, tailored lawn-mowing recommendations,
 * and a multi-day ForecastDay breakdown for the LawnPulse dashboard.
 */
public class WeatherResponse {

    // Resolved city/region name or ZIP code displayed on the weather card
    private String location;

    // Current air temperature in degrees Fahrenheit
    private double temperatureF;

    // Apparent "feels-like" temperature accounting for humidity and wind
    private double feelsLikeF;

    // Relative humidity percentage (0–100)
    private int humidity;

    // Current wind speed in miles per hour
    private int windMph;

    // Current probability of precipitation as a percentage (0–100)
    private int precipitationChance;

    // Short summary of current sky/weather conditions (e.g., "Clear", "Partly Cloudy")
    private String condition;

    // Formatted timestamp indicating when the weather data was fetched or generated
    private String updatedAt;

    // Overall mowing suitability rating calculated by WeatherService (e.g., "Ideal", "Fair", "Avoid")
    private String mowingCategory;

    // Actionable lawn-care tip based on current temperature, rain chance, and wind
    private String mowingAdvice;

    // Multi-day forecast entries; initialized to an empty list to avoid null pointer issues
    private List<ForecastDay> forecast = new ArrayList<>();

    // Default no-arg constructor required by Jackson for JSON serialization/deserialization
    public WeatherResponse() {
    }

    // Full constructor used by WeatherService to assemble the complete weather payload
    public WeatherResponse(
            String location,
            double temperatureF,
            double feelsLikeF,
            int humidity,
            int windMph,
            int precipitationChance,
            String condition,
            String updatedAt,
            String mowingCategory,
            String mowingAdvice,
            List<ForecastDay> forecast
    ) {
        this.location = location;
        this.temperatureF = temperatureF;
        this.feelsLikeF = feelsLikeF;
        this.humidity = humidity;
        this.windMph = windMph;
        this.precipitationChance = precipitationChance;
        this.condition = condition;
        this.updatedAt = updatedAt;
        this.mowingCategory = mowingCategory;
        this.mowingAdvice = mowingAdvice;
        this.forecast = forecast;
    }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public double getTemperatureF() { return temperatureF; }
    public void setTemperatureF(double temperatureF) { this.temperatureF = temperatureF; }

    public double getFeelsLikeF() { return feelsLikeF; }
    public void setFeelsLikeF(double feelsLikeF) { this.feelsLikeF = feelsLikeF; }

    public int getHumidity() { return humidity; }
    public void setHumidity(int humidity) { this.humidity = humidity; }

    public int getWindMph() { return windMph; }
    public void setWindMph(int windMph) { this.windMph = windMph; }

    public int getPrecipitationChance() { return precipitationChance; }
    public void setPrecipitationChance(int precipitationChance) { this.precipitationChance = precipitationChance; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public String getMowingCategory() { return mowingCategory; }
    public void setMowingCategory(String mowingCategory) { this.mowingCategory = mowingCategory; }

    public String getMowingAdvice() { return mowingAdvice; }
    public void setMowingAdvice(String mowingAdvice) { this.mowingAdvice = mowingAdvice; }

    public List<ForecastDay> getForecast() { return forecast; }
    public void setForecast(List<ForecastDay> forecast) { this.forecast = forecast; }
}