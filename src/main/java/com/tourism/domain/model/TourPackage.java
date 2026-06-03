package com.tourism.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entitate centrală a domeniului.
 * Construit exclusiv prin TourPackage.Builder (Pattern BUILDER).
 * Clonat prin TourTemplate (Pattern PROTOTYPE).
 */
@Entity
@Table(name = "tour_packages")
@Getter
@NoArgsConstructor
public class TourPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "tour_type", nullable = false)
    private TourType tourType;

    @Column(nullable = false)
    private String destination;

    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Column(nullable = false)
    private int capacity;

    @Column(name = "available_seats", nullable = false)
    private int availableSeats;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "is_template", nullable = false)
    private boolean isTemplate;

    /** Controlează dacă turul apare în lista publică /tours. */
    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "tourPackage", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ItineraryItem> itineraryItems = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void decrementAvailableSeats(int count) {
        if (availableSeats < count) throw new IllegalStateException("Locuri insuficiente");
        availableSeats -= count;
    }

    public void incrementAvailableSeats(int count) {
        availableSeats = Math.min(availableSeats + count, capacity);
    }

    /** Comutare stare template (folosit din Admin panel). */
    public void toggleTemplate() {
        this.isTemplate = !this.isTemplate;
    }

    /** Comutare vizibilitate în lista publică /tours. */
    public void toggleActive() {
        this.active = !this.active;
    }

    /** Actualizează câmpurile editabile (folosit la editare din Admin). */
    public void update(String name, String description, String destination,
                       java.math.BigDecimal basePrice, int capacity,
                       java.time.LocalDate startDate, java.time.LocalDate endDate,
                       TourType tourType) {
        this.name        = name;
        this.description = description;
        this.destination = destination;
        this.basePrice   = basePrice;
        this.capacity    = capacity;
        this.startDate   = startDate;
        this.endDate     = endDate;
        this.tourType    = tourType;
    }

    // ─────────────────────────────────────────────────────────────
    // PATTERN: BUILDER
    // ─────────────────────────────────────────────────────────────
    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String name;
        private String description;
        private TourType tourType;
        private String destination;
        private BigDecimal basePrice;
        private int capacity;
        private LocalDate startDate;
        private LocalDate endDate;
        private boolean isTemplate = false;
        private boolean active     = true;

        private Builder() {}

        public Builder name(String name)             { this.name = name;           return this; }
        public Builder description(String desc)      { this.description = desc;     return this; }
        public Builder tourType(TourType type)       { this.tourType = type;        return this; }
        public Builder destination(String dest)      { this.destination = dest;     return this; }
        public Builder basePrice(BigDecimal price)   { this.basePrice = price;      return this; }
        public Builder capacity(int capacity)        { this.capacity = capacity;    return this; }
        public Builder startDate(LocalDate d)        { this.startDate = d;          return this; }
        public Builder endDate(LocalDate d)          { this.endDate = d;            return this; }
        public Builder asTemplate(boolean t)         { this.isTemplate = t;         return this; }

        public TourPackage build() {
            if (name == null || name.isBlank())
                throw new IllegalStateException("Numele turului este obligatoriu");
            if (tourType == null)
                throw new IllegalStateException("Tipul turului este obligatoriu");
            if (destination == null)
                throw new IllegalStateException("Destinația este obligatorie");
            if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) <= 0)
                throw new IllegalStateException("Prețul de bază trebuie să fie pozitiv");
            if (capacity <= 0)
                throw new IllegalStateException("Capacitatea trebuie să fie pozitivă");
            if (startDate == null || endDate == null || !endDate.isAfter(startDate))
                throw new IllegalStateException("Datele turului sunt invalide");

            TourPackage pkg    = new TourPackage();
            pkg.name           = name;
            pkg.description    = description;
            pkg.tourType       = tourType;
            pkg.destination    = destination;
            pkg.basePrice      = basePrice;
            pkg.capacity       = capacity;
            pkg.availableSeats = capacity;
            pkg.startDate      = startDate;
            pkg.endDate        = endDate;
            pkg.isTemplate     = isTemplate;
            pkg.active         = active;
            return pkg;
        }
    }
}
