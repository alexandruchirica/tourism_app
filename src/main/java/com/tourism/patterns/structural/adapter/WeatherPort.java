package com.tourism.patterns.structural.adapter;

/**
 * Pattern: ADAPTER — interfața internă (Target)
 *
 * Contractul pe care îl consumă serviciile interne.
 * Complet decuplat de API-ul extern OpenWeatherMap.
 */
public interface WeatherPort {
    WeatherInfo getWeatherForDestination(String destination);

    record WeatherInfo(
            String destination,
            double temperatureCelsius,
            String condition,
            int humidity,
            boolean isSuitableForTour
    ) {}
}
