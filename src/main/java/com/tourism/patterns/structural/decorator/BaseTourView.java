package com.tourism.patterns.structural.decorator;

import com.tourism.domain.model.TourPackage;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * ConcreteComponent — baza decorată de Decorator.
 */
public class BaseTourView implements TourPackageDecorator {

    private final TourPackage tourPackage;

    public BaseTourView(TourPackage tourPackage) {
        this.tourPackage = tourPackage;
    }

    @Override public String getName()         { return tourPackage.getName(); }
    @Override public String getDescription()  { return tourPackage.getDescription(); }
    @Override public BigDecimal getPrice()    { return tourPackage.getBasePrice(); }
    @Override public List<String> getExtras() { return new ArrayList<>(); }
}
