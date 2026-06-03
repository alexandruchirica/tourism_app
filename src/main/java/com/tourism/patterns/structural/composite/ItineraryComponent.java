package com.tourism.patterns.structural.composite;

import java.util.List;

/**
 * Pattern: COMPOSITE — Component abstract
 *
 * Leaf (Activity) și Composite (Day, Destination) sunt tratate uniform.
 * Structura:
 *   Itinerary (Composite)
 *     └─ Day 1 (Composite)
 *           └─ Destination: Atena (Composite)
 *                 └─ Activity: Acropolis (Leaf)
 *                 └─ Activity: Muzeul Național (Leaf)
 */
public interface ItineraryComponent {
    String getTitle();
    String getSummary();
    int getDurationMinutes();
    List<ItineraryComponent> getChildren();
    boolean isLeaf();

    default void print(String indent) {
        System.out.println(indent + getTitle() + " (" + getDurationMinutes() + " min)");
        getChildren().forEach(c -> c.print(indent + "  "));
    }
}
