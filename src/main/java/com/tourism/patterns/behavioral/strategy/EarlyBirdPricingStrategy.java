package com.tourism.patterns.behavioral.strategy;

import com.tourism.domain.model.TourPackage;
import com.tourism.patterns.creational.singleton.TourismConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class EarlyBirdPricingStrategy implements PricingStrategy {

    private static final BigDecimal DISCOUNT = new BigDecimal("0.85"); // 15% reducere

    private final TourismConfig config;

    @Override
    public BigDecimal calculate(TourPackage tour, int participants) {
        long daysUntilTour = ChronoUnit.DAYS.between(LocalDate.now(), tour.getStartDate());
        BigDecimal pricePerPerson = daysUntilTour >= config.getEarlyBirdDays()
                ? tour.getBasePrice().multiply(DISCOUNT)
                : tour.getBasePrice();

        return pricePerPerson
                .multiply(BigDecimal.valueOf(participants))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getStrategyName() { return "EARLY_BIRD"; }
}
