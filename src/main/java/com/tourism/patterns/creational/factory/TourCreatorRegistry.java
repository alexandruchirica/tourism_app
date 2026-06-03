package com.tourism.patterns.creational.factory;

import com.tourism.domain.model.TourType;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Registry care rezolvă TourCreator-ul corect după TourType.
 * Elimină if/switch din service — deschis la extensie (OCP).
 */
@Component
public class TourCreatorRegistry {

    private final Map<TourType, TourCreator> creators;

    public TourCreatorRegistry(AdventureTourCreator adventure,
                                CulturalTourCreator cultural,
                                BeachTourCreator beach) {
        this.creators = Map.of(
                TourType.ADVENTURE, adventure,
                TourType.CULTURAL,  cultural,
                TourType.BEACH,     beach
        );
    }

    public TourCreator getCreator(TourType type) {
        TourCreator creator = creators.get(type);
        if (creator == null)
            throw new IllegalArgumentException("Tip tur necunoscut: " + type);
        return creator;
    }
}
