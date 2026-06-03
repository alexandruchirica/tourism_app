package com.tourism.patterns.creational.abstractfactory;

/**
 * Pattern: ABSTRACT FACTORY
 *
 * Creează familii de notificări corelate (Email + SMS).
 * Switch-ul provider (mock/sendgrid/twilio) se face o singură dată
 * în application.yml. Codul business nu știe ce provider concret folosește.
 */
public interface NotificationFactory {
    NotificationMessage createEmailNotification();
    NotificationMessage createSmsNotification();
}
