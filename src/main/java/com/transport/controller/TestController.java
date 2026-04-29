package com.transport.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.transport.service.ReservationService;

@Controller
public class TestController {
    
    @Autowired
    private ReservationService reservationService;

    @GetMapping("/admin/reservations/test")
    public String testReservations(Model model) {
        try {
            // Test simple
            long count = reservationService.countAllReservations();
            model.addAttribute("count", count);
            return "test-reservations";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            e.printStackTrace();
            return "error/500";
        }
    }
}
