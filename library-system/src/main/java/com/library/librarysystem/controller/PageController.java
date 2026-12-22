package com.library.librarysystem.controller;

import com.library.librarysystem.service.CurrentUserService;
import com.library.librarysystem.service.StatisticsService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.Map;

@Controller
public class PageController {

    private final StatisticsService statisticsService;
    private final CurrentUserService currentUserService;

    public PageController(StatisticsService statisticsService, CurrentUserService currentUserService) {
        this.statisticsService = statisticsService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

    @GetMapping({"/", "/home"})
    public String home(Model model, Authentication authentication) {
        Map<String, Object> overview = statisticsService.overview();
        model.addAllAttributes(overview);
        model.addAttribute("monthBorrows", statisticsService.borrowCountSince(
                LocalDate.now().withDayOfMonth(1).atStartOfDay()));
        model.addAttribute("topBooks", statisticsService.topBooks(5));
        model.addAttribute("overdueCount", statisticsService.overdue().size());
        model.addAttribute("username", authentication == null ? "" : authentication.getName());
        model.addAttribute("roleLabel", roleLabel());
        return "home";
    }

    private String roleLabel() {
        if (currentUserService.isAdmin()) {
            return "系统管理员";
        }
        if (currentUserService.isLibrarian()) {
            return "图书管理员";
        }
        return "普通读者";
    }
}
