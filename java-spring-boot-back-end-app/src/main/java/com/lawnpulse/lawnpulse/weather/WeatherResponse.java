package com.lawnpulse.lawnpulse.weather;

import java.util.ArrayList;
import java.util.List;

public class WeatherResponse {
    private String location;
    private double temperatureF;
    private double feelsLikeF;
    private int humidity;
    private int windMph;
    private int precipitationChance;
    private String condition;
    private String updatedAt;
    private String mowingCategory;
    private String mowingAdvice;
    private List<ForecastDay> forecast = new ArrayList<>();

    public WeatherResponse() {
    }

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