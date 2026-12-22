package com.library.librarysystem.controller;

import com.library.librarysystem.service.CatalogService;
import com.library.librarysystem.service.CurrentUserService;
import com.library.librarysystem.service.ReservationService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final CurrentUserService currentUserService;
    private final CatalogService catalogService;

    public ReservationController(ReservationService reservationService,
                                 CurrentUserService currentUserService,
                                 CatalogService catalogService) {
        this.reservationService = reservationService;
        this.currentUserService = currentUserService;
        this.catalogService = catalogService;
    }

    @GetMapping
    public String mine(@RequestParam(defaultValue = "0") int page, Model model) {
        reservationService.expireReady();
        model.addAttribute("reservations",
                reservationService.myReservations(currentUserService.currentReaderId(), PageRequest.of(page, 10)));
        model.addAttribute("books", catalogService.search(null, null, null, null, PageRequest.of(0, 100)));
        return "reservations";
    }

    @PostMapping
    public String reserve(@RequestParam Long bookId) {
        reservationService.reserve(currentUserService.currentReaderId(), bookId);
        return "redirect:/reservations?success";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id) {
        reservationService.cancel(id, currentUserService.currentReaderId());
        return "redirect:/reservations";
    }

    @PostMapping("/{id}/pickup")
    public String pickup(@PathVariable Long id) {
        reservationService.completePickup(id);
        return "redirect:/reservations/manage?success";
    }

    @GetMapping("/manage")
    public String manage(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("reservations", reservationService.allReservations(PageRequest.of(page, 20)));
        return "reservation-manage";
    }
}
