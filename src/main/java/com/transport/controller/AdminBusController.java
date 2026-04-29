package com.transport.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.transport.entity.Bus;
import com.transport.service.BusService;

@Controller
@RequestMapping("/admin/bus")
public class AdminBusController {
    @Autowired
    private BusService busService;

     @GetMapping
    public String listBuses(Model model) {
        List<Bus> buses = busService.findAll();
        model.addAttribute("buses", buses);
        return "admin/bus-list";
    }

    @GetMapping("/add")
    public String addBusForm(Model model) {
        model.addAttribute("bus", new Bus());
        return "admin/bus-form";
    }

    @PostMapping("/save")
    public String saveBus(@ModelAttribute Bus bus) {
        busService.save(bus);
        return "redirect:/admin/bus";
    }

    @GetMapping("/edit/{id}")
    public String editBus(@PathVariable Long id, Model model) {
        Bus bus = busService.findById(id);
        model.addAttribute("bus", bus);
        return "admin/bus-form";
    }

    @GetMapping("/delete/{id}")
    public String deleteBus(@PathVariable Long id) {
        busService.deleteById(id);
        return "redirect:/admin/bus";
    }
}