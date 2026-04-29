package com.transport.controller;

import com.transport.entity.User;
import com.transport.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public String listUsers(Model model) {
        List<User> users = userService.findAll();
        model.addAttribute("users", users);
        return "admin/user-list";
    }

    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        User user = userService.findById(id);
        model.addAttribute("user", user);
        return "admin/user-form";
    }

    @PostMapping("/save")
    public String saveUser(@ModelAttribute User user,
                           @RequestParam(value = "password", required = false) String password,
                           @RequestParam(value = "file", required = false) MultipartFile file,
                           RedirectAttributes redirectAttributes) {
        try {
            User userToSave;
            if (user.getId() != null) {
                User existing = userService.findById(user.getId());
                if (existing == null) {
                    redirectAttributes.addFlashAttribute("error", "Utilisateur introuvable");
                    return "redirect:/admin/users";
                }

                existing.setUsername(user.getUsername());
                existing.setFirstName(user.getFirstName());
                existing.setLastName(user.getLastName());
                existing.setEmail(user.getEmail());
                existing.setPhone(user.getPhone());
                existing.setRoles(user.getRoles());

                if (password != null && !password.isBlank()) {
                    existing.setPassword(passwordEncoder.encode(password));
                }
                userToSave = existing;
            } else {
                if (password == null || password.isBlank()) {
                    redirectAttributes.addFlashAttribute("error", "Le mot de passe est obligatoire");
                    return "redirect:/admin/users/new";
                }
                user.setPassword(passwordEncoder.encode(password));
                userToSave = user;
            }

            userService.saveUserWithProfilePicture(userToSave, file);
            redirectAttributes.addFlashAttribute("message", "Utilisateur sauvegarde avec succes");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la sauvegarde: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/new")
    public String showAddUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/user-form";
    }
}
