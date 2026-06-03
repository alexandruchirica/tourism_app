package com.tourism.domain.repository;

import com.tourism.domain.model.TourPackage;
import com.tourism.domain.model.TourType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TourPackageRepository extends JpaRepository<TourPackage, Long> {

    List<TourPackage> findByIsTemplateTrueOrderByName();

    @Query("""
           SELECT t FROM TourPackage t
           WHERE t.active = true
             AND t.availableSeats >= :seats
             AND t.startDate >= :from
             AND (:type IS NULL OR t.tourType = :type)
           ORDER BY t.startDate
           """)
    List<TourPackage> searchAvailable(@Param("seats") int minSeats,
                                      @Param("from")  LocalDate from,
                                      @Param("type")  TourType type);
}
