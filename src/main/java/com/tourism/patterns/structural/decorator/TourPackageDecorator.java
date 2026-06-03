package com.tourism.patterns.structural.decorator;

import java.math.BigDecimal;
import java.util.List;

/**
 * Pattern: DECORATOR — interfața Component
 *
 * Adaugă comportament (prețuri extra, descrieri) fără a modifica entitatea JPA.
 * Decoratorii se compun: Insurance(Guide(Meals(base))) → prețuri aditive.
 */
public interface TourPackageDecorator {
    String getName();
    String getDescription();
    BigDecimal getPrice();
    List<String> getExtras();
}
