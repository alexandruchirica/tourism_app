package com.tourism.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BookingRequest(
        @NotNull Long tourId,
        @Min(1) int participants,
        boolean withInsurance,
        boolean withGuide,
        boolean withMeals
) {}
