package com.tourism.patterns.behavioral.command;

import com.tourism.domain.model.Booking;

/**
 * Pattern: COMMAND — interfața Command
 *
 * Beneficii concrete:
 * 1. Undo — anulare restaurează starea anterioară
 * 2. Audit trail — fiecare comandă se persistă în booking_commands
 * 3. Decuplare — invoker nu știe ce face comanda
 */
public interface BookingCommandInterface {
    Booking execute();
    Booking undo();
    String getCommandType();
}
