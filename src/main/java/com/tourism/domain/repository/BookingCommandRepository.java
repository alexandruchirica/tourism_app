package com.tourism.domain.repository;

import com.tourism.domain.model.BookingCommand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingCommandRepository extends JpaRepository<BookingCommand, Long> {
    List<BookingCommand> findByBookingIdOrderByExecutedAtDesc(Long bookingId);
}
