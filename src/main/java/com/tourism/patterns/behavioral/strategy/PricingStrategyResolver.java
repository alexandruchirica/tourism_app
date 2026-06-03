package com.tourism.patterns.behavioral.strategy;

import com.tourism.domain.model.TourPackage;
import com.tourism.patterns.creational.singleton.TourismConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Selectează automat strategia de pricing optimă pentru un booking.
 * Ordinea de prioritate: EarlyBird > Group > Seasonal > Standard.
 */
@Component
@RequiredArgsConstructor
public class PricingStrategyResolver {

    private final TourismConfig               config;
    private final EarlyBirdPricingStrategy    earlyBird;
    private final GroupDiscountPricingStrategy group;
    private final SeasonalPricingStrategy     seasonal;
    private final StandardPricingStrategy     standard;

    public PricingStrategy resolve(TourPackage tour, int participants) {
        long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), tour.getStartDate());

        if (daysUntil >= config.getEarlyBirdDays()) return earlyBird;
        if (participants >= 8)                       return group;
        if (config.getSeasonalPeakMonths()
                .contains(tour.getStartDate().getMonthValue())) return seasonal;
        return standard;
    }
}
