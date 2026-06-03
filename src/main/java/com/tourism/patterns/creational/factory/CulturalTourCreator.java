package com.tourism.patterns.creational.factory;

import com.tourism.domain.model.TourPackage;
import com.tourism.domain.model.TourType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component("culturalTourCreator")
public class CulturalTourCreator extends TourCreator {

    @Override
    public TourPackage createTour(String name, String destination,
                                  BigDecimal basePrice, int capacity,
                                  LocalDate startDate, LocalDate endDate) {
        return TourPackage.builder()
                .name(name)
                .description("Tur cultural — patrimoniu, istorie și gastronomie locală")
                .tourType(TourType.CULTURAL)
                .destination(destination)
                .basePrice(basePrice)
                .capacity(Math.min(capacity, 30))
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }
}
