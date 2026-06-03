package com.tourism.patterns.behavioral.observer;

/**
 * Pattern: OBSERVER — interfața Observer
 *
 * Orice handler de eveniment implementează această interfață.
 * Subject-ul (BookingEventBus) nu cunoaște tipul concret al observatorilor.
 */
public interface BookingObserver {
    void onBookingEvent(BookingEvent event);
    boolean supports(BookingEvent.EventType eventType);
}
