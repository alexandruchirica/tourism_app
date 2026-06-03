package com.tourism.web.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO pentru formularul de clonare tur din template (Pattern PROTOTYPE).
 */
@Data
public class CloneTourForm {

    @NotBlank(message = "Numele este obligatoriu")
    @Size(max = 100, message = "Maxim 100 caractere")
    private String newName;

    @NotNull(message = "Data de start este obligatorie")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "Data de sfârșit este obligatorie")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @NotNull(message = "Multiplicatorul este obligatoriu")
    @DecimalMin(value = "0.1", message = "Minimum 0.1")
    @DecimalMax(value = "5.0", message = "Maximum 5.0")
    private BigDecimal priceMultiplier = BigDecimal.ONE;
}
