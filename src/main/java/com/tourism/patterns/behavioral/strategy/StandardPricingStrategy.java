package com.tourism.patterns.behavioral.strategy;

import com.tourism.domain.model.TourPackage;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StandardPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculate(TourPackage tour, int participants) {
        return tour.getBasePrice().multiply(BigDecimal.valueOf(participants));
    }

    @Override
    public String getStrategyName() { return "STANDARD"; }
}
