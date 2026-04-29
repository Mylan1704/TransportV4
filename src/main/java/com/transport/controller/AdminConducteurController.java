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

import com.transport.entity.Conducteur;
import com.transport.service.ConducteurService;

@Controller
@RequestMapping("/admin/conducteurs")
public class AdminConducteurController {
    @Autowired
    private ConducteurService conducteurService;

    @GetMapping
    public String listConducteurs(Model model) {
        List<Conducteur> conducteurs = conducteurService.findAll();
        model.addAttribute("conducteurs", conducteurs);
        return "admin/conducteur-list";
    }

    @GetMapping("/add")
    public String addConducteurForm(Model model) {
        model.addAttribute("conducteur", new Conducteur());
        return "admin/conducteur-form";
    }

    @PostMapping("/save")
    public String saveConducteur(@ModelAttribute Conducteur conducteur) {
        conducteurService.save(conducteur);
        return "redirect:/admin/conducteurs";
    }

    @GetMapping("/edit/{id}")
    public String editConducteur(@PathVariable Long id, Model model) {
        Conducteur conducteur = conducteurService.findById(id);
        model.addAttribute("conducteur", conducteur);
        return "admin/conducteur-form";
    }

    @GetMapping("/delete/{id}")
    public String deleteConducteur(@PathVariable Long id) {
        conducteurService.deleteById(id);
        return "redirect:/admin/conducteurs";
    }
}