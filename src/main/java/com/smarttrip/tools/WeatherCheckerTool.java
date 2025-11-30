package com.smarttrip.tools;


import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class WeatherCheckerTool {

    @Value("${weather.api-key:demo}")
    private String apiKey;

    @Tool("Checks weather conditions for a destination in a specific month and provides travel recommendations based on climate")
    public Map<String, String> checkWeather(String destination, String month) {
        log.info("🌤️ Checking weather for {} in {}", destination, month);

        Map<String, String> weatherInfo = new HashMap<>();

        String season = getSeasonForMonth(month);
        Map<String, String> climateData = getClimateData(destination, season);

        weatherInfo.put("season", season);
        weatherInfo.put("temperature", climateData.get("temperature"));
        weatherInfo.put("conditions", climateData.get("conditions"));
        weatherInfo.put("recommendation", climateData.get("recommendation"));

        return weatherInfo;
    }

    private String getSeasonForMonth(String month) {
        if (month == null) return "Summer";

        return switch (month.toLowerCase()) {
            case "december", "january", "february" -> "Winter";
            case "march", "april", "may" -> "Spring";
            case "june", "july", "august" -> "Summer";
            case "september", "october", "november" -> "Autumn";
            default -> "Summer";
        };
    }

    private Map<String, String> getClimateData(String destination, String season) {
        Map<String, String> data = new HashMap<>();

        if (destination.equalsIgnoreCase("Paris") || destination.equalsIgnoreCase("London")) {
            switch (season) {
                case "Winter" -> {
                    data.put("temperature", "3-8°C");
                    data.put("conditions", "Cold, rainy with occasional snow");
                    data.put("recommendation", "Pack warm clothes and rain gear. Museums and indoor attractions are great!");
                }
                case "Spring" -> {
                    data.put("temperature", "12-18°C");
                    data.put("conditions", "Mild, blooming gardens");
                    data.put("recommendation", "Perfect for walking tours and outdoor cafes. Light jacket recommended.");
                }
                case "Summer" -> {
                    data.put("temperature", "20-25°C");
                    data.put("conditions", "Warm and pleasant");
                    data.put("recommendation", "Ideal weather! Great for all activities. Popular tourist season.");
                }
                default -> {
                    data.put("temperature", "10-16°C");
                    data.put("conditions", "Cool with colorful foliage");
                    data.put("recommendation", "Beautiful season for photography. Pack layers.");
                }
            }
        }
        else if (destination.equalsIgnoreCase("Rome") || destination.equalsIgnoreCase("Barcelona")) {
            switch (season) {
                case "Winter" -> {
                    data.put("temperature", "8-15°C");
                    data.put("conditions", "Mild, occasional rain");
                    data.put("recommendation", "Off-season means fewer tourists! Light jacket needed.");
                }
                case "Spring" -> {
                    data.put("temperature", "15-22°C");
                    data.put("conditions", "Pleasant and sunny");
                    data.put("recommendation", "Best time to visit! Perfect for sightseeing and outdoor dining.");
                }
                case "Summer" -> {
                    data.put("temperature", "25-32°C");
                    data.put("conditions", "Hot and sunny");
                    data.put("recommendation", "Very hot! Stay hydrated, use sunscreen. Plan indoor activities midday.");
                }
                default -> {
                    data.put("temperature", "16-24°C");
                    data.put("conditions", "Warm and comfortable");
                    data.put("recommendation", "Excellent weather for all activities. Less crowded than summer.");
                }
            }
        }
        else if (destination.equalsIgnoreCase("Dubai")) {
            switch (season) {
                case "Winter" -> {
                    data.put("temperature", "20-28°C");
                    data.put("conditions", "Perfect, sunny and warm");
                    data.put("recommendation", "Best time to visit Dubai! Ideal beach weather.");
                }
                case "Summer" -> {
                    data.put("temperature", "35-45°C");
                    data.put("conditions", "Extremely hot and humid");
                    data.put("recommendation", "Very hot! Stay in air-conditioned places. Indoor malls recommended.");
                }
                default -> {
                    data.put("temperature", "25-35°C");
                    data.put("conditions", "Hot but manageable");
                    data.put("recommendation", "Warm weather. Early morning or evening activities recommended.");
                }
            }
        }
        else {
            data.put("temperature", "15-25°C");
            data.put("conditions", "Pleasant weather");
            data.put("recommendation", "Good weather for traveling. Pack versatile clothing.");
        }

        return data;
    }
}