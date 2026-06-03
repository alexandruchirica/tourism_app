package com.tourism.web.dto;

import com.tourism.domain.model.TourType;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO mutabil pentru formularul admin de creare/editare tur.
 * Folosim @Data (nu record) pentru compatibilitate cu th:field Thymeleaf.
 */
@Data
public class AdminTourForm {

    @NotBlank(message = "Numele este obligatoriu")
    @Size(max = 100, message = "Maxim 100 caractere")
    private String name;

    @NotNull(message = "Tipul turului este obligatoriu")
    private TourType tourType;

    @NotBlank(message = "Destinația este obligatorie")
    private String destination;

    private String description;

    @NotNull(message = "Prețul este obligatoriu")
    @DecimalMin(value = "1.00", message = "Prețul minim este €1")
    private BigDecimal basePrice;

    @Min(value = 1, message = "Capacitatea minimă este 1")
    @Max(value = 200, message = "Capacitatea maximă este 200")
    private int capacity;

    @NotNull(message = "Data de start este obligatorie")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "Data de sfârșit este obligatorie")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    private boolean isTemplate = false;
}
