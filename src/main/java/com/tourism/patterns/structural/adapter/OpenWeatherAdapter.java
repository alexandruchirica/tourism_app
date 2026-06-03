package com.tourism.patterns.structural.adapter;

import com.tourism.patterns.creational.singleton.TourismConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

/**
 * Pattern: ADAPTER (Object Adapter)
 *
 * Adaptează răspunsul JSON al OpenWeatherMap API la interfața internă WeatherPort.
 * Dacă API-ul extern se schimbă, modificăm DOAR acest fișier.
 * Service-urile interne nu știu nimic despre structura JSON externă.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OpenWeatherAdapter implements WeatherPort {

    private final TourismConfig        config;
    private final WebClient.Builder    webClientBuilder;

    @Override
    public WeatherInfo getWeatherForDestination(String destination) {
        try {
            WebClient client = webClientBuilder
                    .baseUrl(config.getWeatherBaseUrl())
                    .build();

            @SuppressWarnings("unchecked")
            Map<String, Object> response = client.get()
                    .uri("/weather?q={city}&appid={key}&units=metric",
                            destination, config.getWeatherApiKey())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return adaptResponse(destination, response);

        } catch (Exception ex) {
            log.warn("Weather API indisponibil pentru '{}', returnez date mock: {}",
                    destination, ex.getMessage());
            return mockWeather(destination);
        }
    }

    @SuppressWarnings("unchecked")
    private WeatherInfo adaptResponse(String destination, Map<String, Object> raw) {
        Map<String, Object> main    = (Map<String, Object>) raw.get("main");
        List<Map<String, Object>> weatherList =
                (List<Map<String, Object>>) raw.get("weather");
        Map<String, Object> weather = weatherList.get(0);

        double temp      = ((Number) main.get("temp")).doubleValue();
        int    humidity  = ((Number) main.get("humidity")).intValue();
        String condition = (String) weather.get("main");

        return new WeatherInfo(destination, temp, condition, humidity,
                isSuitable(temp, condition));
    }

    private WeatherInfo mockWeather(String destination) {
        return new WeatherInfo(destination, 22.0, "Clear", 55, true);
    }

    private boolean isSuitable(double temp, String condition) {
        return temp >= 10 && temp <= 38 && !"Thunderstorm".equals(condition);
    }
}
