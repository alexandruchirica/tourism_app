package com.tourism.patterns.behavioral.observer;

import com.tourism.domain.model.Booking;

import java.time.LocalDateTime;

/**
 * Pattern: OBSERVER — evenimentul publicat
 *
 * Imutabil (record), transportă starea completă a booking-ului.
 * Observatorii nu pot modifica booking-ul.
 */
public record BookingEvent(
        EventType     eventType,
        Booking       booking,
        LocalDateTime occurredAt
) {
    public enum EventType {
        BOOKING_CONFIRMED,
        BOOKING_CANCELLED,
        BOOKING_PENDING
    }

    public static BookingEvent confirmed(Booking booking) {
        return new BookingEvent(EventType.BOOKING_CONFIRMED, booking, LocalDateTime.now());
    }

    public static BookingEvent cancelled(Booking booking) {
        return new BookingEvent(EventType.BOOKING_CANCELLED, booking, LocalDateTime.now());
    }
}
