package com.lawnpulse.lawnpulse.weather;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Service layer responsible for fetching live weather conditions and a 5-day forecast
 * from OpenWeatherMap, translating raw weather metrics into LawnPulse mowing advice,
 * and providing safe fallback data when an API key is missing or an external call fails.
 */
@Service
public class WeatherService {

    // Spring HTTP client used to make outbound GET requests to OpenWeatherMap
    private final RestClient restClient = RestClient.create();

    // Jackson JSON parser used to read fields from OpenWeatherMap JSON responses
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Reads API key from application.properties (defaults to empty string if unset)
    @Value("${weather.api.key:}")
    private String apiKey;

    // Base URL for OpenWeatherMap v2.5 endpoints
    @Value("${weather.api.base-url:https://api.openweathermap.org/data/2.5}")
    private String baseUrl;

    // Default city used when the frontend does not supply a location query parameter
    @Value("${weather.default-location:St. Louis,MO,US}")
    private String defaultLocation;

    /**
     * Fetches current conditions and a multi-day forecast for the requested location,
     * falling back to static sample data if no API key is configured or the request fails.
     */
    public WeatherResponse getWeather(String location) {
        String city = (location == null || location.isBlank())
                ? defaultLocation
                : location.trim();

        // Use local fallback weather if no OpenWeatherMap API key is configured
        if (apiKey == null || apiKey.isBlank()) {
            return fallbackWeather(city);
        }

        try {
            // 1. Fetch current weather conditions from /weather
            String encodedCity = city.trim().replace(" ", "%20");
            URI currentUrl = URI.create(baseUrl + "/weather?q=" + encodedCity + "&units=imperial&appid=" + apiKey);
            String currentJson = restClient.get().uri(currentUrl).retrieve().body(String.class);
            JsonNode currentData = objectMapper.readTree(currentJson);

            // Guard against unexpected or error JSON payloads (e.g., invalid city name)
            if (currentData == null || !currentData.has("main")) {
                return fallbackWeather(city);
            }

            String resolvedLocation = currentData.path("name").asText(city);
            double tempF = Math.round(currentData.path("main").path("temp").asDouble(72.0));
            double feelsLikeF = Math.round(currentData.path("main").path("feels_like").asDouble(tempF));
            int humidity = currentData.path("main").path("humidity").asInt(48);
            int windMph = (int) Math.round(currentData.path("wind").path("speed").asDouble(6.0));
            String condition = currentData.path("weather").path(0).path("main").asText("Clear");

            // 2. Fetch 5-day / 3-hour forecast from /forecast and roll up into daily summaries
            URI forecastUrl = URI.create(baseUrl + "/forecast?q=" + encodedCity + "&units=imperial&appid=" + apiKey);
            String forecastJson = restClient.get().uri(forecastUrl).retrieve().body(String.class);
            JsonNode forecastData = objectMapper.readTree(forecastJson);

            List<ForecastDay> dailyForecast = buildDailyForecast(forecastData);
            int precipChance = dailyForecast.isEmpty() ? 10 : dailyForecast.get(0).getPrecipitationChance();

            // 3. Determine mowing suitability category and build forecast-aware lawn-care advice
            String mowingCategory = determineCategory(condition, tempF);
            String mowingAdvice = buildMowingAdvice(mowingCategory, dailyForecast);
            String updatedAt = LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));

            return new WeatherResponse(
                    resolvedLocation,
                    tempF,
                    feelsLikeF,
                    humidity,
                    windMph,
                    precipChance,
                    condition,
                    updatedAt,
                    mowingCategory,
                    mowingAdvice,
                    dailyForecast
            );
        } catch (Exception ex) {
            // Gracefully degrade to fallback weather on network errors, timeouts, or invalid locations
            return fallbackWeather(city);
        }
    }

    /**
     * Groups OpenWeatherMap's 3-hour forecast intervals by calendar date (YYYY-MM-DD)
     * to compute each day's overall high temperature, low temperature, max precipitation
     * probability, and representative sky condition.
     */
    private List<ForecastDay> buildDailyForecast(JsonNode forecastData) {
        List<ForecastDay> days = new ArrayList<>();
        if (forecastData == null || !forecastData.has("list")) {
            return days;
        }

        // Group 3-hour intervals by YYYY-MM-DD while preserving chronological insertion order
        Map<String, List<JsonNode>> byDate = new LinkedHashMap<>();
        for (JsonNode entry : forecastData.path("list")) {
            String dtTxt = entry.path("dt_txt").asText("");
            if (dtTxt.length() >= 10) {
                String dateKey = dtTxt.substring(0, 10);
                byDate.computeIfAbsent(dateKey, k -> new ArrayList<>()).add(entry);
            }
        }

        for (Map.Entry<String, List<JsonNode>> entry : byDate.entrySet()) {
            LocalDate date = LocalDate.parse(entry.getKey());
            String dayLabel = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            double maxTemp = -999;
            double minTemp = 999;
            double maxPop = 0;
            String representativeCondition = "Clear";

            for (JsonNode slot : entry.getValue()) {
                double slotMax = slot.path("main").path("temp_max").asDouble(70.0);
                double slotMin = slot.path("main").path("temp_min").asDouble(55.0);
                double pop = slot.path("pop").asDouble(0.0);
                String slotCond = slot.path("weather").path(0).path("main").asText("Clear");

                if (slotMax > maxTemp) maxTemp = slotMax;
                if (slotMin < minTemp) minTemp = slotMin;
                if (pop > maxPop) maxPop = pop;

                // Prioritize Rain/Thunderstorm if any slot that day has rain, else prefer midday weather
                if (slotCond.equalsIgnoreCase("Rain") || slotCond.equalsIgnoreCase("Thunderstorm")) {
                    representativeCondition = slotCond;
                } else if (slot.path("dt_txt").asText("").contains("12:00:00")
                        && !representativeCondition.equalsIgnoreCase("Rain")) {
                    representativeCondition = slotCond;
                }
            }

            days.add(new ForecastDay(
                    dayLabel,
                    representativeCondition,
                    (int) Math.round(maxTemp),
                    (int) Math.round(minTemp),
                    (int) Math.round(maxPop * 100) // Convert OpenWeatherMap's 0.0–1.0 probability to 0–100%
            ));
        }

        return days;
    }

    /**
     * Classifies current weather into one of four lawn-care buckets used by the UI badge
     * and advice generator: "Cold / Snow", "Rainy", "Extreme Heat", or "Sunny".
     */
    private String determineCategory(String condition, double tempF) {
        if (condition.equalsIgnoreCase("Snow")
                || condition.equalsIgnoreCase("Sleet")
                || condition.equalsIgnoreCase("Blizzard")
                || tempF <= 40.0) {
            return "Cold / Snow";
        }
        if (condition.equalsIgnoreCase("Rain")
                || condition.equalsIgnoreCase("Drizzle")
                || condition.equalsIgnoreCase("Thunderstorm")) {
            return "Rainy";
        }
        if (tempF >= 90.0) {
            return "Extreme Heat";
        }
        return "Sunny";
    }

    /**
     * Generates a human-friendly mowing recommendation based on today's category
     * and scans upcoming forecast days to warn the user ahead of approaching rain or snow.
     */
    private String buildMowingAdvice(String category, List<ForecastDay> forecast) {
        if ("Cold / Snow".equals(category)) {
            return "Hold off on mowing. Cold or snowy conditions keep grass dormant and can damage frozen turf.";
        }
        if ("Rainy".equals(category)) {
            return "Skip mowing today. Mowing wet grass can damage the lawn and clump turf.";
        }
        if ("Extreme Heat".equals(category)) {
            return "Mow in the early morning or evening. Avoid mowing during mid-day heat stress.";
        }

        // Check upcoming days (starting at index 1 = tomorrow) for rain, snow, or >= 50% precip chance
        for (int i = 1; i < forecast.size(); i++) {
            ForecastDay upcoming = forecast.get(i);
            String upcomingCond = upcoming.getCondition() != null ? upcoming.getCondition().toLowerCase() : "";
            if (upcomingCond.contains("rain")
                    || upcomingCond.contains("thunderstorm")
                    || upcomingCond.contains("snow")
                    || upcoming.getPrecipitationChance() >= 50) {
                return "Great day to mow! Dry conditions ensure a clean, sharp cut. Precipitation is expected "
                        + upcoming.getDay() + ", so mow before then.";
            }
        }

        return "Great day to mow! Dry conditions ensure a clean, sharp cut.";
    }

    /**
     * Returns realistic sample weather data so the dashboard remains functional during
     * local development or demos even without an OpenWeatherMap API key.
     */
    private WeatherResponse fallbackWeather(String city) {
        List<ForecastDay> fallbackDays = List.of(
                new ForecastDay("Fri", "Sunny", 72, 54, 10),
                new ForecastDay("Sat", "Clouds", 70, 52, 20),
                new ForecastDay("Sun", "Rain", 63, 50, 70),
                new ForecastDay("Mon", "Clouds", 60, 47, 15),
                new ForecastDay("Tue", "Clouds", 64, 45, 10)
        );
        return new WeatherResponse(
                city,
                72.0,
                70.0,
                48,
                6,
                10,
                "Sunny",
                "9:05 AM",
                "Sunny",
                "Great day to mow! Dry conditions ensure a clean, sharp cut. Rain is expected Sun, so mow before then.",
                fallbackDays
        );
    }
}