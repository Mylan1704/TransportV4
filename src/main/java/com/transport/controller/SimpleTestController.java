package com.transport.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SimpleTestController {

    @GetMapping("/admin/reservations/simple-test")
    public String simpleTest(Model model) {
        model.addAttribute("message", "Test simple réussi !");
        return "simple-test";
    }
}
