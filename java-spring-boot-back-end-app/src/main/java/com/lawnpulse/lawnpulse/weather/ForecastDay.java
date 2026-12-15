package com.lawnpulse.lawnpulse.weather;

/**
 * Data model representing a single day's weather forecast returned to the frontend.
 * Used inside weather response payloads so the dashboard can display daily temperature
 * ranges, sky conditions, and rain probabilities to help users plan lawn and garden care.
 */
public class ForecastDay {

    // Display label for the day (e.g., "Today", "Tue", or "2026-12-15")
    private String day;

    // Short weather summary (e.g., "Sunny", "Partly Cloudy", "Light Rain")
    private String condition;

    // Forecasted daytime high temperature in degrees Fahrenheit
    private int highF;

    // Forecasted overnight low temperature in degrees Fahrenheit
    private int lowF;

    // Estimated chance of rain/precipitation as a percentage (0–100)
    private int precipitationChance;

    // Default no-arg constructor required by Jackson for JSON serialization/deserialization
    public ForecastDay() {
    }

    // Convenience constructor used by the weather service to build daily forecast entries
    public ForecastDay(String day, String condition, int highF, int lowF, int precipitationChance) {
        this.day = day;
        this.condition = condition;
        this.highF = highF;
        this.lowF = lowF;
        this.precipitationChance = precipitationChance;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public int getHighF() {
        return highF;
    }

    public void setHighF(int highF) {
        this.highF = highF;
    }

    public int getLowF() {
        return lowF;
    }

    public void setLowF(int lowF) {
        this.lowF = lowF;
    }

    public int getPrecipitationChance() {
        return precipitationChance;
    }

    public void setPrecipitationChance(int precipitationChance) {
        this.precipitationChance = precipitationChance;
    }
}