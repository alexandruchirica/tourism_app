package com.tourism.patterns.creational.factory;

import com.tourism.domain.model.TourPackage;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Pattern: FACTORY METHOD
 *
 * Definește interfața pentru crearea unui TourPackage.
 * Subclasele decid ce tip concret creează, injectând invariante specifice.
 * Adăugarea unui nou tip de tur = o nouă subclasă, zero modificări existente (OCP).
 */
public abstract class TourCreator {

    public abstract TourPackage createTour(String name, String destination,
                                           BigDecimal basePrice, int capacity,
                                           LocalDate startDate, LocalDate endDate);

    public TourPackage createAndConfigure(String name, String destination,
                                          BigDecimal basePrice, int capacity,
                                          LocalDate startDate, LocalDate endDate) {
        TourPackage tour = createTour(name, destination, basePrice, capacity, startDate, endDate);
        applyDefaults(tour);
        return tour;
    }

    protected void applyDefaults(TourPackage tour) {}
}
