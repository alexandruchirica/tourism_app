package com.tourism.patterns.behavioral.strategy;

import com.tourism.domain.model.TourPackage;
import com.tourism.patterns.creational.singleton.TourismConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
public class SeasonalPricingStrategy implements PricingStrategy {

    private static final BigDecimal PEAK_MULTIPLIER = new BigDecimal("1.35");

    private final TourismConfig config;

    @Override
    public BigDecimal calculate(TourPackage tour, int participants) {
        boolean isPeak = config.getSeasonalPeakMonths()
                .contains(tour.getStartDate().getMonthValue());

        BigDecimal multiplier = isPeak ? PEAK_MULTIPLIER : BigDecimal.ONE;
        return tour.getBasePrice()
                .multiply(multiplier)
                .multiply(BigDecimal.valueOf(participants))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getStrategyName() { return "SEASONAL"; }
}
