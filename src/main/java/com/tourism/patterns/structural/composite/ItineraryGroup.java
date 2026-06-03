package com.tourism.patterns.structural.composite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Composite — conține alți ItineraryComponent (Leaf sau alt Composite).
 * Durata totală = suma recursivă a copiilor.
 */
public class ItineraryGroup implements ItineraryComponent {

    private final String title;
    private final String summary;
    private final List<ItineraryComponent> children = new ArrayList<>();

    public ItineraryGroup(String title, String summary) {
        this.title   = title;
        this.summary = summary;
    }

    public void add(ItineraryComponent component)    { children.add(component); }
    public void remove(ItineraryComponent component) { children.remove(component); }

    @Override public String getTitle()   { return title; }
    @Override public String getSummary() { return summary; }

    @Override
    public int getDurationMinutes() {
        return children.stream().mapToInt(ItineraryComponent::getDurationMinutes).sum();
    }

    @Override
    public List<ItineraryComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override public boolean isLeaf() { return false; }
}
