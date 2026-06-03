package com.tourism.web.dto;

import com.tourism.domain.model.TourType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTourRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull TourType tourType,
        @NotBlank String destination,
        @NotNull @DecimalMin("0.01") BigDecimal basePrice,
        @Min(1) int capacity,
        @NotNull @Future LocalDate startDate,
        @NotNull @Future LocalDate endDate
) {}
