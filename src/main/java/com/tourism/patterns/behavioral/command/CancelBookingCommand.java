package com.tourism.patterns.behavioral.command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tourism.domain.model.Booking;
import com.tourism.domain.repository.BookingCommandRepository;
import com.tourism.domain.repository.BookingRepository;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

/**
 * Comandă concretă: anulează o rezervare existentă.
 * Undo restaurează statusul anterior.
 */
@Slf4j
public class CancelBookingCommand implements BookingCommandInterface {

    private final BookingRepository        bookingRepository;
    private final BookingCommandRepository commandRepository;
    private final Booking                  booking;
    private final ObjectMapper             objectMapper;

    private String previousStatus;

    public CancelBookingCommand(BookingRepository bookingRepository,
                                BookingCommandRepository commandRepository,
                                Booking booking, ObjectMapper objectMapper) {
        this.bookingRepository  = bookingRepository;
        this.commandRepository  = commandRepository;
        this.booking            = booking;
        this.objectMapper       = objectMapper;
    }

    @Override
    public Booking execute() {
        if (!booking.isCancellable()) {
            throw new IllegalStateException(
                    "Booking #" + booking.getId() + " nu poate fi anulat (status: " + booking.getStatus() + ")");
        }
        previousStatus = booking.getStatus();
        booking.setStatus("CANCELLED");
        booking.setCancelledAt(LocalDateTime.now());

        Booking saved = bookingRepository.save(booking);
        persistAudit(saved);
        log.info("Booking #{} anulat (status anterior: {})", saved.getId(), previousStatus);
        return saved;
    }

    @Override
    public Booking undo() {
        if (previousStatus == null)
            throw new IllegalStateException("Undo imposibil — comanda nu a fost executată");
        booking.setStatus(previousStatus);
        booking.setCancelledAt(null);
        log.info("Booking #{} restaurat la status '{}'", booking.getId(), previousStatus);
        return bookingRepository.save(booking);
    }

    @Override
    public String getCommandType() { return "CANCEL"; }

    private void persistAudit(Booking b) {
        try {
            String json = objectMapper.writeValueAsString(
                    new AuditData(b.getId(), previousStatus, "CANCELLED",
                            LocalDateTime.now().toString()));
            commandRepository.save(com.tourism.domain.model.BookingCommand.builder()
                    .booking(b)
                    .commandType("CANCEL")
                    .commandData(json)
                    .build());
        } catch (Exception e) {
            log.error("Eroare audit CancelCommand: {}", e.getMessage());
        }
    }

    record AuditData(Long bookingId, String fromStatus, String toStatus, String at) {}
}
