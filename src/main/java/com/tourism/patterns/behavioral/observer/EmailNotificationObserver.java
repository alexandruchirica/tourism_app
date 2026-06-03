package com.tourism.patterns.behavioral.observer;

import com.tourism.domain.model.Notification;
import com.tourism.domain.repository.NotificationRepository;
import com.tourism.patterns.creational.abstractfactory.NotificationFactory;
import com.tourism.patterns.creational.abstractfactory.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailNotificationObserver implements BookingObserver {

    private final NotificationFactory    notificationFactory;
    private final NotificationRepository notificationRepository;

    @Override
    public void onBookingEvent(BookingEvent event) {
        NotificationMessage email = notificationFactory.createEmailNotification();

        String subject = buildSubject(event);
        String body    = buildBody(event);
        String to      = event.booking().getUser().getEmail();

        email.send(to, subject, body);

        notificationRepository.save(Notification.builder()
                .user(event.booking().getUser())
                .booking(event.booking())
                .channel("EMAIL")
                .subject(subject)
                .message(body)
                .sentAt(LocalDateTime.now())
                .status("SENT")
                .build());
    }

    @Override
    public boolean supports(BookingEvent.EventType eventType) {
        return eventType == BookingEvent.EventType.BOOKING_CONFIRMED
                || eventType == BookingEvent.EventType.BOOKING_CANCELLED;
    }

    private String buildSubject(BookingEvent event) {
        return switch (event.eventType()) {
            case BOOKING_CONFIRMED -> "Rezervare confirmată — " + event.booking().getTourPackage().getName();
            case BOOKING_CANCELLED -> "Rezervare anulată — " + event.booking().getTourPackage().getName();
            default                -> "Actualizare rezervare #" + event.booking().getId();
        };
    }

    private String buildBody(BookingEvent event) {
        var booking = event.booking();
        return """
               Dragă %s,

               Rezervarea dvs. #%d pentru turul "%s" a fost %s.
               Suma finală: €%.2f
               Participanți: %d

               Cu stimă,
               Echipa Tourism App
               """.formatted(
                booking.getUser().getFullName(),
                booking.getId(),
                booking.getTourPackage().getName(),
                event.eventType() == BookingEvent.EventType.BOOKING_CONFIRMED
                        ? "CONFIRMATĂ" : "ANULATĂ",
                booking.getFinalAmount(),
                booking.getParticipants()
        );
    }
}
