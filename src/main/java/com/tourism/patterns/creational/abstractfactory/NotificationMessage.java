package com.tourism.patterns.creational.abstractfactory;

/**
 * Produs abstract al Abstract Factory.
 */
public interface NotificationMessage {
    void send(String recipient, String subject, String body);
    String getChannel();
}
