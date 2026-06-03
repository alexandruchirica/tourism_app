package com.tourism.patterns.behavioral.strategy;

import com.tourism.domain.model.TourPackage;
import com.tourism.patterns.creational.singleton.TourismConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
public class GroupDiscountPricingStrategy implements PricingStrategy {

    private static final int        GROUP_THRESHOLD = 8;
    private static final BigDecimal GROUP_DISCOUNT  = new BigDecimal("0.80"); // 20%

    private final TourismConfig config;

    @Override
    public BigDecimal calculate(TourPackage tour, int participants) {
        if (participants > config.getMaxGroupSize()) {
            throw new IllegalArgumentException(
                    "Depășit limita maximă de " + config.getMaxGroupSize() + " participanți");
        }
        BigDecimal multiplier = participants >= GROUP_THRESHOLD
                ? GROUP_DISCOUNT : BigDecimal.ONE;
        return tour.getBasePrice()
                .multiply(multiplier)
                .multiply(BigDecimal.valueOf(participants))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getStrategyName() { return "GROUP_DISCOUNT"; }
}
