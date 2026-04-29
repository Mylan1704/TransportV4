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

import com.transport.entity.Entretien;
import com.transport.repository.ComposantRepository;
import com.transport.service.EntretienService;

@Controller
@RequestMapping("/admin/entretiens")
public class AdminEntretienController {
    @Autowired
    private EntretienService entretienService;
    @Autowired
    private ComposantRepository composantRepository;

    @GetMapping
    public String listEntretiens(Model model) {
        List<Entretien> entretiens = entretienService.findAll();
        model.addAttribute("entretiens", entretiens);
        return "admin/entretien-list";
    }

    @GetMapping("/add")
    public String addEntretienForm(Model model) {
        model.addAttribute("entretien", new Entretien());
        model.addAttribute("composants", composantRepository.findAll());
        return "admin/entretien-form";
    }

    @PostMapping("/save")
    public String saveEntretien(@ModelAttribute Entretien entretien) {
        entretienService.save(entretien);
        return "redirect:/admin/entretiens";
    }

    @GetMapping("/edit/{id}")
    public String editEntretien(@PathVariable Long id, Model model) {
        Entretien entretien = entretienService.findById(id);
        model.addAttribute("entretien", entretien);
        model.addAttribute("composants", composantRepository.findAll());
        return "admin/entretien-form";
    }

    @GetMapping("/delete/{id}")
    public String deleteEntretien(@PathVariable Long id) {
        entretienService.deleteById(id);
        return "redirect:/admin/entretiens";
    }
}