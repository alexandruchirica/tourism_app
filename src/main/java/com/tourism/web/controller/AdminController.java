package com.tourism.web.controller;

import com.tourism.domain.model.TourType;
import com.tourism.domain.repository.BookingRepository;
import com.tourism.domain.repository.UserRepository;
import com.tourism.domain.service.TourService;
import com.tourism.web.dto.AdminTourForm;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final TourService       tourService;
    private final BookingRepository bookingRepository;
    private final UserRepository    userRepository;

    /** Dashboard admin */
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("allTours",      tourService.findAll());
        model.addAttribute("allBookings",   bookingRepository.findAll());
        model.addAttribute("totalUsers",    userRepository.count());
        model.addAttribute("totalTours",    tourService.findAll().size());
        model.addAttribute("totalBookings", bookingRepository.count());
        return "admin/dashboard";
    }

    /* ────────── CREARE ────────── */

    @GetMapping("/tours/new")
    public String newTourForm(Model model) {
        model.addAttribute("tourForm",  new AdminTourForm());
        model.addAttribute("tourTypes", TourType.values());
        model.addAttribute("editMode",  false);
        return "admin/tour-form";
    }

    @PostMapping("/tours")
    public String saveTour(@Valid @ModelAttribute("tourForm") AdminTourForm form,
                           BindingResult result, Model model,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("tourTypes", TourType.values());
            model.addAttribute("editMode", false);
            return "admin/tour-form";
        }
        try {
            var tour = tourService.createTourFromForm(form);
            redirectAttributes.addFlashAttribute("success",
                    "Turul \"" + tour.getName() + "\" a fost adăugat!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    /* ────────── EDITARE ────────── */

    @GetMapping("/tours/{id}/edit")
    public String editTourForm(@PathVariable Long id, Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            var tour = tourService.findById(id);
            // Pre-populăm formularul cu valorile existente
            AdminTourForm form = new AdminTourForm();
            form.setName(tour.getName());
            form.setTourType(tour.getTourType());
            form.setDestination(tour.getDestination());
            form.setDescription(tour.getDescription());
            form.setBasePrice(tour.getBasePrice());
            form.setCapacity(tour.getCapacity());
            form.setStartDate(tour.getStartDate());
            form.setEndDate(tour.getEndDate());
            model.addAttribute("tourForm",  form);
            model.addAttribute("tourTypes", TourType.values());
            model.addAttribute("editMode",  true);
            model.addAttribute("tourId",    id);
            return "admin/tour-form";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin";
        }
    }

    @PostMapping("/tours/{id}/edit")
    public String updateTour(@PathVariable Long id,
                             @Valid @ModelAttribute("tourForm") AdminTourForm form,
                             BindingResult result, Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("tourTypes", TourType.values());
            model.addAttribute("editMode",  true);
            model.addAttribute("tourId",    id);
            return "admin/tour-form";
        }
        try {
            var tour = tourService.updateTour(id, form);
            redirectAttributes.addFlashAttribute("success",
                    "Turul \"" + tour.getName() + "\" a fost actualizat!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    /* ────────── VIZIBILITATE ────────── */

    @PostMapping("/tours/{id}/toggle-active")
    public String toggleActive(@PathVariable Long id,
                               RedirectAttributes redirectAttributes) {
        try {
            var tour = tourService.toggleActive(id);
            String stare = tour.isActive() ? "vizibil în /tours" : "ascuns din /tours";
            redirectAttributes.addFlashAttribute("success",
                    "Turul \"" + tour.getName() + "\" este acum " + stare + ".");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    /* ────────── ȘTERGERE ────────── */

    @PostMapping("/tours/{id}/delete")
    public String deleteTour(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        try {
            String name = tourService.findById(id).getName();
            tourService.deleteTour(id);
            redirectAttributes.addFlashAttribute("success",
                    "Turul \"" + name + "\" a fost șters.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error",
                    "Nu s-a putut șterge: " + ex.getMessage());
        }
        return "redirect:/admin";
    }
}
