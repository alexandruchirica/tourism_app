package com.tourism.patterns.behavioral.strategy;

import com.tourism.domain.model.TourPackage;

import java.math.BigDecimal;

/**
 * Pattern: STRATEGY — interfața algoritmului de prețuri
 *
 * La runtime, BookingFacade selectează strategia potrivită fără a cunoaște
 * implementarea concretă. Adăugarea unui nou model de pricing = o nouă clasă (OCP).
 */
public interface PricingStrategy {
    BigDecimal calculate(TourPackage tour, int participants);
    String getStrategyName();
}
