package com.transport.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.transport.entity.Bus;
import com.transport.entity.Conducteur;
import com.transport.service.BusService;
import com.transport.service.ConducteurService;

@Controller
@RequestMapping("/admin/assignations")
public class AdminAssignationController {
    
    @Autowired
    private BusService busService;
    
    @Autowired
    private ConducteurService conducteurService;

    @GetMapping
    public String listAssignations(Model model) {
        model.addAttribute("buses", busService.findAll());
        model.addAttribute("conducteurs", conducteurService.findAll());
        return "admin/assignation-list";
    }

    @PostMapping("/{busId}")
    public String assignConducteur(@PathVariable Long busId,
                                   @RequestParam(required = false) Long conducteurId,
                                   RedirectAttributes redirectAttributes) {
        Bus bus = busService.findById(busId);
        if (bus == null) {
            redirectAttributes.addFlashAttribute("error", "Bus introuvable");
            return "redirect:/admin/assignations";
        }

        if (conducteurId == null) {
            bus.setConducteur(null);
            busService.save(bus);
            redirectAttributes.addFlashAttribute("message", "Assignation retiree");
            return "redirect:/admin/assignations";
        }

        Conducteur conducteur = conducteurService.findById(conducteurId);
        if (conducteur == null) {
            redirectAttributes.addFlashAttribute("error", "Conducteur introuvable");
            return "redirect:/admin/assignations";
        }

        List<Bus> buses = busService.findAll();
        for (Bus currentBus : buses) {
            if (currentBus.getConducteur() != null
                && currentBus.getConducteur().getId().equals(conducteurId)
                && !currentBus.getId().equals(busId)) {
                currentBus.setConducteur(null);
                busService.save(currentBus);
            }
        }

        bus.setConducteur(conducteur);
        busService.save(bus);
        redirectAttributes.addFlashAttribute("message", "Conducteur assigne avec succes");
        return "redirect:/admin/assignations";
    }
}
