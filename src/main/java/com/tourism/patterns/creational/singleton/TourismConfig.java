package com.tourism.patterns.creational.singleton;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Pattern: SINGLETON (Spring @Component — bean scope implicit singleton)
 *
 * Un singur punct de adevăr pentru configurația operațională a platformei.
 * Orice service care are nevoie de parametri globali injectează acest bean.
 */
@Component
public class TourismConfig {

    @Value("${tourism.config.max-group-size:50}")
    private int maxGroupSize;

    @Value("${tourism.config.early-bird-days:30}")
    private int earlyBirdDays;

    @Value("${tourism.config.seasonal-peak-months:6,7,8,12}")
    private String seasonalPeakMonthsRaw;

    @Value("${tourism.weather.api-key:demo-key}")
    private String weatherApiKey;

    @Value("${tourism.weather.base-url}")
    private String weatherBaseUrl;

    @Value("${tourism.notification.provider:mock}")
    private String notificationProvider;

    public int getMaxGroupSize()    { return maxGroupSize; }
    public int getEarlyBirdDays()   { return earlyBirdDays; }
    public String getWeatherApiKey()     { return weatherApiKey; }
    public String getWeatherBaseUrl()    { return weatherBaseUrl; }
    public String getNotificationProvider() { return notificationProvider; }

    public List<Integer> getSeasonalPeakMonths() {
        return Arrays.stream(seasonalPeakMonthsRaw.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .toList();
    }
}
