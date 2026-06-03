package com.tourism.patterns.creational.prototype;

import com.tourism.domain.model.TourPackage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Pattern: PROTOTYPE
 *
 * Clonează template-uri de tururi existente pentru a crea variante
 * sezoniere sau personalizate fără a reconstrui de la zero.
 * Nu modifică originalul — imutabilitate garantată prin Builder.
 */
public class TourTemplate {

    private final TourPackage source;

    public TourTemplate(TourPackage source) {
        if (!source.isTemplate()) {
            throw new IllegalArgumentException(
                    "Poate fi folosit ca template doar un tur marcat isTemplate=true");
        }
        this.source = source;
    }

    public TourPackage cloneWithNewDates(String newName,
                                         LocalDate startDate,
                                         LocalDate endDate,
                                         BigDecimal priceMultiplier) {
        BigDecimal newPrice = source.getBasePrice()
                .multiply(priceMultiplier)
                .setScale(2, RoundingMode.HALF_UP);

        return TourPackage.builder()
                .name(newName)
                .description(source.getDescription())
                .tourType(source.getTourType())
                .destination(source.getDestination())
                .basePrice(newPrice)
                .capacity(source.getCapacity())
                .startDate(startDate)
                .endDate(endDate)
                .asTemplate(false)
                .build();
    }

    public TourPackage cloneForSeason(String seasonSuffix,
                                       LocalDate startDate,
                                       LocalDate endDate) {
        return cloneWithNewDates(
                source.getName() + " — " + seasonSuffix,
                startDate, endDate, BigDecimal.ONE);
    }

    public TourPackage getSource() { return source; }
}
