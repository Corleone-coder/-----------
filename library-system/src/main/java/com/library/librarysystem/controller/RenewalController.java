package com.library.librarysystem.controller;

import com.library.librarysystem.service.CurrentUserService;
import com.library.librarysystem.service.RenewalService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RenewalController {

    private final RenewalService renewalService;
    private final CurrentUserService currentUserService;

    public RenewalController(RenewalService renewalService, CurrentUserService currentUserService) {
        this.renewalService = renewalService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/renew")
    public String renew(@RequestParam Long recordId) {
        renewalService.renew(recordId, currentUserService.currentReaderId());
        return "redirect:/borrow/mine?renewed";
    }
}
