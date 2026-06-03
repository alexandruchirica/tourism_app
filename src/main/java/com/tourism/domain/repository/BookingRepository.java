package com.tourism.domain.repository;

import com.tourism.domain.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByBookedAtDesc(Long userId);
    List<Booking> findByTourPackageIdAndStatusNot(Long tourId, String status);
    boolean existsByTourPackageIdAndStatusNot(Long tourId, String status);
    long countByTourPackageId(Long tourId);
}
