package com.library.librarysystem.controller;

import com.library.librarysystem.service.StatisticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.util.Map;

@Controller
@RequestMapping("/stats")
public class StatsController {

    private final StatisticsService statisticsService;

    public StatsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public String page(Model model) {
        Map<String, Object> overview = statisticsService.overview();
        model.addAllAttributes(overview);
        model.addAttribute("monthBorrows", statisticsService.borrowCountSince(
                LocalDate.now().withDayOfMonth(1).atStartOfDay()));
        model.addAttribute("topBooks", statisticsService.topBooks(10));
        model.addAttribute("overdueRecords", statisticsService.overdue());
        return "statistics";
    }
}
