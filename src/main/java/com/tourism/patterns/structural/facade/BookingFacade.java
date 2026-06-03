package com.tourism.patterns.structural.facade;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tourism.domain.model.Booking;
import com.tourism.domain.model.TourPackage;
import com.tourism.domain.model.User;
import com.tourism.domain.repository.BookingCommandRepository;
import com.tourism.domain.repository.BookingRepository;
import com.tourism.domain.repository.TourPackageRepository;
import com.tourism.patterns.behavioral.command.BookingCommandInvoker;
import com.tourism.patterns.behavioral.command.CancelBookingCommand;
import com.tourism.patterns.behavioral.command.CreateBookingCommand;
import com.tourism.patterns.behavioral.observer.BookingEvent;
import com.tourism.patterns.behavioral.observer.BookingEventBus;
import com.tourism.patterns.behavioral.strategy.PricingStrategy;
import com.tourism.patterns.behavioral.strategy.PricingStrategyResolver;
import com.tourism.patterns.structural.decorator.BaseTourView;
import com.tourism.patterns.structural.decorator.GuideDecorator;
import com.tourism.patterns.structural.decorator.InsuranceDecorator;
import com.tourism.patterns.structural.decorator.MealsDecorator;
import com.tourism.patterns.structural.decorator.TourPackageDecorator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Pattern: FACADE
 *
 * Un singur punct de intrare pentru operația complexă de booking.
 * Orchestrează:
 *   1. Validare disponibilitate (Repository)
 *   2. Aplicare Decorator (extras opționale)
 *   3. Calcul preț (Strategy via Resolver)
 *   4. Execuție Command (creare booking persistent + audit)
 *   5. Publicare Event (Observer notifică async)
 *
 * Controller-ul apelează doar facade.book() — nu cunoaște niciun pattern.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BookingFacade {

    private final TourPackageRepository    tourPackageRepository;
    private final BookingRepository        bookingRepository;
    private final BookingCommandRepository commandRepository;
    private final PricingStrategyResolver  pricingResolver;
    private final BookingCommandInvoker    invoker;
    private final BookingEventBus          eventBus;
    private final ObjectMapper             objectMapper;

    @Transactional
    public Booking book(User user, Long tourId, int participants,
                        boolean withInsurance, boolean withGuide, boolean withMeals) {

        // 1. Validare disponibilitate
        TourPackage tour = tourPackageRepository.findById(tourId)
                .orElseThrow(() -> new IllegalArgumentException("Tur #" + tourId + " inexistent"));

        if (tour.getAvailableSeats() < participants) {
            throw new IllegalStateException("Locuri insuficiente: disponibile="
                    + tour.getAvailableSeats() + ", solicitate=" + participants);
        }

        // 2. Aplică Decorator-ii selectați de utilizator
        TourPackageDecorator decoratedTour = new BaseTourView(tour);
        if (withInsurance) decoratedTour = new InsuranceDecorator(decoratedTour);
        if (withGuide)     decoratedTour = new GuideDecorator(decoratedTour);
        if (withMeals) {
            int days = (int) ChronoUnit.DAYS.between(tour.getStartDate(), tour.getEndDate());
            decoratedTour = new MealsDecorator(decoratedTour, days);
        }
        List<String> extras = decoratedTour.getExtras();

        // 3. Calculează prețul cu Strategy selectată automat
        PricingStrategy strategy    = pricingResolver.resolve(tour, participants);
        BigDecimal      basePrice   = strategy.calculate(tour, participants);
        BigDecimal      extrasTotal = decoratedTour.getPrice()
                .subtract(tour.getBasePrice())
                .multiply(BigDecimal.valueOf(participants));
        BigDecimal      finalAmount = basePrice.add(extrasTotal.max(BigDecimal.ZERO));

        log.info("Booking: user={} tour={} participants={} strategy={} total={}",
                user.getUsername(), tour.getName(), participants,
                strategy.getStrategyName(), finalAmount);

        // 4. Execuție Command (persistă + audit trail)
        CreateBookingCommand command = new CreateBookingCommand(
                bookingRepository, commandRepository,
                user, tour, participants, basePrice, finalAmount,
                strategy, extras, objectMapper);

        Booking booking = invoker.execute(user.getId(), command);

        // 5. Notifică observatorii async
        eventBus.publish(BookingEvent.confirmed(booking));

        return booking;
    }

    @Transactional
    public Booking cancel(Long bookingId, User requestingUser) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Booking #" + bookingId + " inexistent"));

        boolean isOwner = booking.getUser().getId().equals(requestingUser.getId());
        boolean isAdmin = "ADMIN".equals(requestingUser.getRole().name());

        if (!isOwner && !isAdmin) {
            throw new SecurityException("Acces interzis la booking #" + bookingId);
        }

        CancelBookingCommand command = new CancelBookingCommand(
                bookingRepository, commandRepository, booking, objectMapper);

        Booking cancelled = invoker.execute(requestingUser.getId(), command);
        eventBus.publish(BookingEvent.cancelled(cancelled));

        return cancelled;
    }
}
