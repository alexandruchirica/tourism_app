package com.tourism.patterns.creational.factory;

import com.tourism.domain.model.TourPackage;
import com.tourism.domain.model.TourType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component("adventureTourCreator")
public class AdventureTourCreator extends TourCreator {

    private static final BigDecimal MIN_PRICE    = new BigDecimal("500.00");
    private static final int        MAX_CAPACITY = 12;

    @Override
    public TourPackage createTour(String name, String destination,
                                  BigDecimal basePrice, int capacity,
                                  LocalDate startDate, LocalDate endDate) {
        return TourPackage.builder()
                .name(name)
                .description("Tur de aventură — activități extreme și natură sălbatică")
                .tourType(TourType.ADVENTURE)
                .destination(destination)
                .basePrice(basePrice.max(MIN_PRICE))
                .capacity(Math.min(capacity, MAX_CAPACITY))
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }
}
