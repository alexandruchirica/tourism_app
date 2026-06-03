package com.tourism.patterns.structural.decorator;

import java.math.BigDecimal;
import java.util.List;

public class GuideDecorator extends AbstractTourDecorator {

    private static final BigDecimal GUIDE_FEE = new BigDecimal("120.00");

    public GuideDecorator(TourPackageDecorator wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal getPrice() {
        return wrapped.getPrice().add(GUIDE_FEE);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " | Ghid certificat inclus (€120)";
    }

    @Override
    public List<String> getExtras() {
        List<String> extras = super.getExtras();
        extras.add("GUIDE");
        return extras;
    }
}
