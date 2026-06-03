package com.tourism.patterns.structural.composite;

import java.util.Collections;
import java.util.List;

/**
 * Leaf — elementul terminal al arborelui de itinerariu. Nu are copii.
 */
public class ActivityLeaf implements ItineraryComponent {

    private final String title;
    private final String summary;
    private final int durationMinutes;

    public ActivityLeaf(String title, String summary, int durationMinutes) {
        this.title           = title;
        this.summary         = summary;
        this.durationMinutes = durationMinutes;
    }

    @Override public String getTitle()               { return title; }
    @Override public String getSummary()             { return summary; }
    @Override public int getDurationMinutes()        { return durationMinutes; }
    @Override public List<ItineraryComponent> getChildren() { return Collections.emptyList(); }
    @Override public boolean isLeaf()                { return true; }
}
