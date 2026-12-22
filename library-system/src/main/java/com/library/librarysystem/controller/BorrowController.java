package com.library.librarysystem.controller;

import com.library.librarysystem.service.BorrowService;
import com.library.librarysystem.service.CurrentUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/borrow")
public class BorrowController {

    private final BorrowService borrowService;
    private final CurrentUserService currentUserService;

    public BorrowController(BorrowService borrowService, CurrentUserService currentUserService) {
        this.borrowService = borrowService;
        this.currentUserService = currentUserService;
    }

    /** 读者自助借阅页：列出可借副本，提交读者编号与副本编号。 */
    @GetMapping
    public String page(Model model) {
        model.addAttribute("isLibrarian", currentUserService.isLibrarian());
        model.addAttribute("readerNo", currentUserService.isLibrarian() ? "" : currentUserService.currentReader().getReaderNo());
        return "borrow";
    }

    @PostMapping
    public String doBorrow(@RequestParam String readerNo, @RequestParam String copyNo) {
        Long operatorId = currentUserService.isLibrarian() ? currentUserService.currentUser().getId() : null;
        borrowService.borrow(readerNo, copyNo, operatorId);
        return "redirect:/borrow?success";
    }

    @GetMapping("/mine")
    public String mine(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<?> records = borrowService.myRecords(currentUserService.currentReaderId(), PageRequest.of(page, 10));
        model.addAttribute("records", records);
        return "my-borrows";
    }

    @GetMapping("/all")
    public String all(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("records", borrowService.allRecords(PageRequest.of(page, 15)));
        return "all-borrows";
    }
}
