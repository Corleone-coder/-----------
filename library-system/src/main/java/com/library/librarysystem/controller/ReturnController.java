package com.library.librarysystem.controller;

import com.library.librarysystem.service.BorrowService;
import com.library.librarysystem.service.ReturnService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/returns")
public class ReturnController {

    private final ReturnService returnService;
    private final BorrowService borrowService;

    public ReturnController(ReturnService returnService, BorrowService borrowService) {
        this.returnService = returnService;
        this.borrowService = borrowService;
    }

    @GetMapping
    public String page(Model model) {
        model.addAttribute("records", borrowService.allRecords(org.springframework.data.domain.PageRequest.of(0, 100)));
        return "returns";
    }

    @PostMapping("/{id}")
    public String doReturn(@PathVariable Long id) {
        returnService.returnByRecordId(id);
        return "redirect:/returns?success";
    }

    @PostMapping("/by-copy")
    public String returnByCopy(@RequestParam String copyNo) {
        returnService.returnByCopyNo(copyNo);
        return "redirect:/returns?success";
    }
}
