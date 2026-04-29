package com.transport.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.transport.service.StatsService;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    @Autowired
    private StatsService statsService;

    @GetMapping({"/stats", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("users", statsService.countUsers());
        model.addAttribute("buses", statsService.countBuses());
        model.addAttribute("lyceens", statsService.countLyceens());
        return "admin/dashboard";
    }
}
