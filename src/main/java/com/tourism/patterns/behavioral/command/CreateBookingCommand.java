package com.tourism.patterns.behavioral.command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tourism.domain.model.Booking;
import com.tourism.domain.model.TourPackage;
import com.tourism.domain.model.User;
import com.tourism.domain.repository.BookingCommandRepository;
import com.tourism.domain.repository.BookingRepository;
import com.tourism.patterns.behavioral.strategy.PricingStrategy;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Comandă concretă: creează o rezervare.
 * Snapshot-ul stării este serializat JSON pentru undo complet.
 */
@Slf4j
public class CreateBookingCommand implements BookingCommandInterface {

    private final BookingRepository        bookingRepository;
    private final BookingCommandRepository commandRepository;
    private final User                     user;
    private final TourPackage              tour;
    private final int                      participants;
    private final BigDecimal               finalAmount;
    private final PricingStrategy          strategy;
    private final List<String>             extras;
    private final ObjectMapper             objectMapper;

    private Booking createdBooking;

    public CreateBookingCommand(BookingRepository bookingRepository,
                                BookingCommandRepository commandRepository,
                                User user, TourPackage tour,
                                int participants, BigDecimal baseAmount,
                                BigDecimal finalAmount, PricingStrategy strategy,
                                List<String> extras, ObjectMapper objectMapper) {
        this.bookingRepository  = bookingRepository;
        this.commandRepository  = commandRepository;
        this.user               = user;
        this.tour               = tour;
        this.participants       = participants;
        this.finalAmount        = finalAmount;
        this.strategy           = strategy;
        this.extras             = extras;
        this.objectMapper       = objectMapper;
    }

    @Override
    public Booking execute() {
        createdBooking = Booking.builder()
                .user(user)
                .tourPackage(tour)
                .status("CONFIRMED")
                .participants(participants)
                .baseAmount(tour.getBasePrice().multiply(BigDecimal.valueOf(participants)))
                .finalAmount(finalAmount)
                .pricingStrategy(strategy.getStrategyName())
                .extras(extras.isEmpty() ? null : String.join(",", extras))
                .build();

        createdBooking = bookingRepository.save(createdBooking);
        persistAudit(createdBooking, "BOOK");

        log.info("Booking #{} creat pentru user '{}' — tur '{}' — €{}",
                createdBooking.getId(), user.getUsername(), tour.getName(), finalAmount);
        return createdBooking;
    }

    @Override
    public Booking undo() {
        if (createdBooking == null)
            throw new IllegalStateException("Nu există booking de anulat");

        createdBooking.setStatus("CANCELLED");
        createdBooking.setCancelledAt(LocalDateTime.now());
        Booking undone = bookingRepository.save(createdBooking);
        persistAudit(undone, "CANCEL");
        log.info("Booking #{} anulat (undo CreateBookingCommand)", undone.getId());
        return undone;
    }

    @Override
    public String getCommandType() { return "BOOK"; }

    private void persistAudit(Booking booking, String type) {
        try {
            String snapshot = objectMapper.writeValueAsString(
                    new BookingSnapshot(booking.getId(), booking.getStatus(),
                            booking.getFinalAmount(), booking.getParticipants()));
            commandRepository.save(com.tourism.domain.model.BookingCommand.builder()
                    .booking(booking)
                    .commandType(type)
                    .commandData(snapshot)
                    .build());
        } catch (Exception e) {
            log.error("Eroare la persistare audit: {}", e.getMessage());
        }
    }

    record BookingSnapshot(Long id, String status, BigDecimal amount, int participants) {}
}
