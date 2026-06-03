package com.tourism.domain.service;

import com.tourism.domain.model.TourPackage;
import com.tourism.domain.model.TourType;
import com.tourism.domain.repository.BookingRepository;
import com.tourism.domain.repository.TourPackageRepository;
import com.tourism.patterns.creational.factory.TourCreatorRegistry;
import com.tourism.patterns.creational.prototype.TourTemplate;
import com.tourism.patterns.structural.adapter.WeatherPort;
import com.tourism.web.dto.AdminTourForm;
import com.tourism.web.dto.CreateTourRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TourService {

    private final TourPackageRepository tourPackageRepository;
    private final TourCreatorRegistry   creatorRegistry;
    private final WeatherPort           weatherPort;
    private final BookingRepository bookingRepository;

    @Transactional
    public TourPackage createTour(CreateTourRequest req) {
        TourPackage tour = creatorRegistry
                .getCreator(req.tourType())
                .createAndConfigure(req.name(), req.destination(),
                        req.basePrice(), req.capacity(),
                        req.startDate(), req.endDate());
        return tourPackageRepository.save(tour);
    }

    /** Pattern PROTOTYPE — clonează un template cu date și preț noi. */
    @Transactional
    public TourPackage cloneFromTemplate(Long templateId, String newName,
                                          LocalDate startDate, LocalDate endDate,
                                          BigDecimal priceMultiplier) {
        TourPackage template = tourPackageRepository.findById(templateId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Template #" + templateId + " inexistent"));

        TourTemplate prototype = new TourTemplate(template);
        TourPackage  cloned    = prototype.cloneWithNewDates(
                newName, startDate, endDate, priceMultiplier);

        log.info("Tur clonat din template '{}' → '{}'", template.getName(), newName);
        return tourPackageRepository.save(cloned);
    }

    public List<TourPackage> searchAvailable(int seats, LocalDate from, TourType type) {
        return tourPackageRepository.searchAvailable(seats, from, type);
    }

    public List<TourPackage> getTemplates() {
        return tourPackageRepository.findByIsTemplateTrueOrderByName();
    }

    public WeatherPort.WeatherInfo getWeather(String destination) {
        return weatherPort.getWeatherForDestination(destination);
    }

    public TourPackage findById(Long id) {
        return tourPackageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tur #" + id + " inexistent"));
    }

    public List<TourPackage> findAll() {
        return tourPackageRepository.findAll();
    }

    /** Creare tur din formularul Admin (folosește Factory Method intern). */
    @Transactional
    public TourPackage createTourFromForm(AdminTourForm form) {
        TourPackage tour = creatorRegistry
                .getCreator(form.getTourType())
                .createAndConfigure(
                        form.getName(),
                        form.getDestination(),
                        form.getBasePrice(),
                        form.getCapacity(),
                        form.getStartDate(),
                        form.getEndDate());
        // suprascrie descrierea dacă adminul a introdus una custom
        if (form.getDescription() != null && !form.getDescription().isBlank()) {
            // folosim Builder pentru a reconstrui cu descriere custom
            TourPackage custom = TourPackage.builder()
                    .name(form.getName())
                    .description(form.getDescription())
                    .tourType(form.getTourType())
                    .destination(form.getDestination())
                    .basePrice(form.getBasePrice())
                    .capacity(form.getCapacity())
                    .startDate(form.getStartDate())
                    .endDate(form.getEndDate())
                    .asTemplate(form.isTemplate())
                    .build();
            return tourPackageRepository.save(custom);
        }
        log.info("Admin a creat turul '{}'", tour.getName());
        return tourPackageRepository.save(tour);
    }

    /** Comută vizibilitatea unui tur în lista publică. */
    @Transactional
    public TourPackage toggleActive(Long id) {
        TourPackage tour = findById(id);
        tour.toggleActive();
        TourPackage saved = tourPackageRepository.save(tour);
        log.info("Vizibilitate toggle: turul '{}' → active={}", saved.getName(), saved.isActive());
        return saved;
    }

    /** Editează câmpurile unui tur existent. */
    @Transactional
    public TourPackage updateTour(Long id, AdminTourForm form) {
        TourPackage tour = findById(id);
        tour.update(form.getName(), form.getDescription(), form.getDestination(),
                    form.getBasePrice(), form.getCapacity(),
                    form.getStartDate(), form.getEndDate(), form.getTourType());
        TourPackage saved = tourPackageRepository.save(tour);
        log.info("Admin a editat turul '{}' (id={})", saved.getName(), id);
        return saved;
    }

    /**
     * Șterge un tur.
     * Refuză dacă există rezervări CONFIRMED sau PENDING (date financiare).
     * Permite ștergerea dacă există DOAR rezervări CANCELLED.
     */
    @Transactional
    public void deleteTour(Long id) {
        TourPackage tour = findById(id);

        boolean hasActiveBookings = bookingRepository
                .existsByTourPackageIdAndStatusNot(id, "CANCELLED");

        if (hasActiveBookings) {
            long total = bookingRepository.countByTourPackageId(id);
            throw new IllegalStateException(
                "Turul \"" + tour.getName() + "\" nu poate fi șters — " +
                "are rezervări active. Anulați mai întâi toate rezervările. " +
                "(Total rezervări: " + total + ")");
        }

        tourPackageRepository.delete(tour);
        log.info("Admin a șters turul '{}' (id={})", tour.getName(), id);
    }
}
