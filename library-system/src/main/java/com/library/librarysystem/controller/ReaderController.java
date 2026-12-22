package com.library.librarysystem.controller;

import com.library.librarysystem.enums.ReaderStatus;
import com.library.librarysystem.service.CurrentUserService;
import com.library.librarysystem.service.ReaderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/readers")
public class ReaderController {

    private final ReaderService readerService;
    private final CurrentUserService currentUserService;

    public ReaderController(ReaderService readerService, CurrentUserService currentUserService) {
        this.readerService = readerService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        Page<com.library.librarysystem.entity.Reader> result =
                readerService.search(keyword, PageRequest.of(page, 10));
        model.addAttribute("readers", result);
        model.addAttribute("keyword", keyword);
        return "readers";
    }

    @GetMapping("/me")
    public String me(Model model) {
        model.addAttribute("reader", currentUserService.currentReader());
        return "reader-me";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("reader", null);
        return "reader-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("reader", readerService.getById(id));
        model.addAttribute("statuses", ReaderStatus.values());
        return "reader-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id,
                       @RequestParam(required = false) String readerNo,
                       @RequestParam String name,
                       @RequestParam(required = false) String phone,
                       @RequestParam(required = false) String email,
                       @RequestParam(required = false) ReaderStatus status) {
        if (id == null) {
            readerService.create(readerNo, name, phone, email);
        } else {
            readerService.update(id, name, phone, email, status);
        }
        return "redirect:/readers?saved";
    }

    @PostMapping("/{id}/status")
    public String setStatus(@PathVariable Long id, @RequestParam ReaderStatus status) {
        readerService.setStatus(id, status);
        return "redirect:/readers";
    }
}
