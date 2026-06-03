package com.tourism.patterns.structural.decorator;

import java.math.BigDecimal;
import java.util.List;

public class MealsDecorator extends AbstractTourDecorator {

    private static final BigDecimal MEALS_FEE_PER_DAY = new BigDecimal("35.00");
    private final int durationDays;

    public MealsDecorator(TourPackageDecorator wrapped, int durationDays) {
        super(wrapped);
        this.durationDays = durationDays;
    }

    @Override
    public BigDecimal getPrice() {
        BigDecimal mealsCost = MEALS_FEE_PER_DAY.multiply(BigDecimal.valueOf(durationDays));
        return wrapped.getPrice().add(mealsCost);
    }

    @Override
    public String getDescription() {
        BigDecimal cost = MEALS_FEE_PER_DAY.multiply(BigDecimal.valueOf(durationDays));
        return wrapped.getDescription() + " | Mese complete incluse €" + cost;
    }

    @Override
    public List<String> getExtras() {
        List<String> extras = super.getExtras();
        extras.add("MEALS");
        return extras;
    }
}
