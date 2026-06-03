package com.tourism.web.controller;

import com.tourism.domain.model.TourPackage;
import com.tourism.domain.model.TourType;
import com.tourism.domain.model.User;
import com.tourism.domain.repository.BookingRepository;
import com.tourism.domain.service.TourService;
import com.tourism.domain.service.UserService;
import com.tourism.patterns.structural.decorator.BaseTourView;
import com.tourism.patterns.structural.decorator.GuideDecorator;
import com.tourism.patterns.structural.decorator.InsuranceDecorator;
import com.tourism.patterns.structural.decorator.MealsDecorator;
import com.tourism.patterns.structural.decorator.TourPackageDecorator;
import com.tourism.patterns.structural.facade.BookingFacade;
import com.tourism.web.dto.BookingRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class TourController {

    private final TourService       tourService;
    private final BookingFacade     bookingFacade;
    private final UserService       userService;
    private final BookingRepository bookingRepository;

    /** Very early date — shows all active tours regardless of departure date. */
    private static final LocalDate SHOW_ALL_FROM = LocalDate.of(2000, 1, 1);

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("tours",
                tourService.searchAvailable(1, SHOW_ALL_FROM, null));
        return "index";
    }

    @GetMapping("/tours")
    public String listTours(@RequestParam(required = false) TourType type,
                             @RequestParam(defaultValue = "1") int seats,
                             Model model) {
        List<TourPackage> tours = tourService.searchAvailable(seats, SHOW_ALL_FROM, type);
        model.addAttribute("tours", tours);
        model.addAttribute("selectedType", type);
        model.addAttribute("tourTypes", TourType.values());
        return "tours/list";
    }

    @GetMapping("/tours/{id}")
    public String tourDetail(@PathVariable Long id, Model model) {
        TourPackage tour = tourService.findById(id);

        int days = (int) ChronoUnit.DAYS.between(tour.getStartDate(), tour.getEndDate());
        TourPackageDecorator base    = new BaseTourView(tour);
        TourPackageDecorator withAll = new MealsDecorator(
                new GuideDecorator(new InsuranceDecorator(base)), days);

        model.addAttribute("tour", tour);
        model.addAttribute("basePrice", base.getPrice());
        model.addAttribute("fullExtrasPrice", withAll.getPrice());
        model.addAttribute("weather", tourService.getWeather(tour.getDestination()));
        model.addAttribute("bookingRequest",
                new BookingRequest(id, 1, false, false, false));
        return "tours/detail";
    }

    @PostMapping("/bookings/create")
    public String createBooking(@Valid @ModelAttribute BookingRequest bookingRequest,
                                BindingResult result,
                                @AuthenticationPrincipal UserDetails principal,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "redirect:/tours/" + bookingRequest.tourId();
        }
        try {
            User user = userService.findByUsername(principal.getUsername());
            var booking = bookingFacade.book(
                    user,
                    bookingRequest.tourId(),
                    bookingRequest.participants(),
                    bookingRequest.withInsurance(),
                    bookingRequest.withGuide(),
                    bookingRequest.withMeals());

            redirectAttributes.addFlashAttribute("success",
                    "Rezervare #" + booking.getId() + " confirmată! Total: €"
                            + booking.getFinalAmount());
            return "redirect:/dashboard";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/tours/" + bookingRequest.tourId();
        }
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails principal,
                                RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(principal.getUsername());
            bookingFacade.cancel(id, user);
            redirectAttributes.addFlashAttribute("success",
                    "Rezervarea #" + id + " a fost anulată.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.findByUsername(principal.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("bookings",
                bookingRepository.findByUserIdOrderByBookedAtDesc(user.getId()));
        return "dashboard";
    }
}
