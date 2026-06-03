package com.tourism.patterns.structural.decorator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Decorator abstract — delegă la componenta înfășurată.
 */
public abstract class AbstractTourDecorator implements TourPackageDecorator {

    protected final TourPackageDecorator wrapped;

    protected AbstractTourDecorator(TourPackageDecorator wrapped) {
        this.wrapped = wrapped;
    }

    @Override public String getName()        { return wrapped.getName(); }
    @Override public String getDescription() { return wrapped.getDescription(); }
    @Override public BigDecimal getPrice()   { return wrapped.getPrice(); }

    @Override
    public List<String> getExtras() {
        return new ArrayList<>(wrapped.getExtras());
    }
}
