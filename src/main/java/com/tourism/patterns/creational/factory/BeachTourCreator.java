package com.tourism.patterns.creational.factory;

import com.tourism.domain.model.TourPackage;
import com.tourism.domain.model.TourType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component("beachTourCreator")
public class BeachTourCreator extends TourCreator {

    @Override
    public TourPackage createTour(String name, String destination,
                                  BigDecimal basePrice, int capacity,
                                  LocalDate startDate, LocalDate endDate) {
        return TourPackage.builder()
                .name(name)
                .description("Vacanță la plajă — relaxare, soare și mare")
                .tourType(TourType.BEACH)
                .destination(destination)
                .basePrice(basePrice)
                .capacity(capacity)
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }
}
