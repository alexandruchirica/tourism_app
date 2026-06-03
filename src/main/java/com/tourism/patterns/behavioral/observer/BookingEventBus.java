package com.tourism.patterns.behavioral.observer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Pattern: OBSERVER — Subject concret
 *
 * Publică evenimentele async (thread pool separat) pentru a nu bloca
 * tranzacția de booking. Observatorii sunt injectați automat de Spring.
 */
@Slf4j
@Component
public class BookingEventBus {

    private final List<BookingObserver> observers;

    public BookingEventBus(List<BookingObserver> observers) {
        this.observers = observers;
        log.info("BookingEventBus inițializat cu {} observatori: {}",
                observers.size(),
                observers.stream().map(o -> o.getClass().getSimpleName()).toList());
    }

    @Async
    public void publish(BookingEvent event) {
        log.debug("Publicare eveniment: {} pentru booking #{}",
                event.eventType(), event.booking().getId());
        observers.stream()
                .filter(o -> o.supports(event.eventType()))
                .forEach(observer -> {
                    try {
                        observer.onBookingEvent(event);
                    } catch (Exception ex) {
                        log.error("Eroare în observer {}: {}",
                                observer.getClass().getSimpleName(), ex.getMessage());
                    }
                });
    }
}
