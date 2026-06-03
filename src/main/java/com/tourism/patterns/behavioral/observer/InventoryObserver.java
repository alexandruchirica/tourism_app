package com.tourism.patterns.behavioral.observer;

import com.tourism.domain.repository.TourPackageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Observator care actualizează locurile disponibile la confirmare/anulare.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryObserver implements BookingObserver {

    private final TourPackageRepository tourPackageRepository;

    @Override
    public void onBookingEvent(BookingEvent event) {
        var tour         = event.booking().getTourPackage();
        int participants = event.booking().getParticipants();

        switch (event.eventType()) {
            case BOOKING_CONFIRMED -> {
                tour.decrementAvailableSeats(participants);
                tourPackageRepository.save(tour);
                log.info("Inventar: -{} locuri pentru turul #{}", participants, tour.getId());
            }
            case BOOKING_CANCELLED -> {
                tour.incrementAvailableSeats(participants);
                tourPackageRepository.save(tour);
                log.info("Inventar: +{} locuri restituite pentru turul #{}", participants, tour.getId());
            }
            default -> {}
        }
    }

    @Override
    public boolean supports(BookingEvent.EventType eventType) {
        return eventType == BookingEvent.EventType.BOOKING_CONFIRMED
                || eventType == BookingEvent.EventType.BOOKING_CANCELLED;
    }
}
