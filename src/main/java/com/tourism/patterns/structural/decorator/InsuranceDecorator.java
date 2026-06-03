package com.tourism.patterns.structural.decorator;

import java.math.BigDecimal;
import java.util.List;

public class InsuranceDecorator extends AbstractTourDecorator {

    private static final BigDecimal INSURANCE_FEE = new BigDecimal("75.00");

    public InsuranceDecorator(TourPackageDecorator wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal getPrice() {
        return wrapped.getPrice().add(INSURANCE_FEE);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " | Asigurare medicală inclus (€75)";
    }

    @Override
    public List<String> getExtras() {
        List<String> extras = super.getExtras();
        extras.add("INSURANCE");
        return extras;
    }
}
