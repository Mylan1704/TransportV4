package com.transport.controller;

import com.transport.entity.User;
import com.transport.repository.UserRepository;
import com.transport.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/edit")
    public String editProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userRepository.findByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        return "profile/edit";
    }

    @GetMapping("/settings")
    public String settings(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userRepository.findByUsername(userDetails.getUsername());
        model.addAttribute("user", user);
        return "profile/settings";
    }

    @PostMapping("/edit")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @ModelAttribute User user,
                                @RequestParam(value = "file", required = false) MultipartFile file,
                                @RequestParam(value = "newPassword", required = false) String newPassword,
                                Model model) {
        User dbUser = userRepository.findByUsername(userDetails.getUsername());
        dbUser.setFirstName(user.getFirstName());
        dbUser.setLastName(user.getLastName());
        dbUser.setEmail(user.getEmail());
        dbUser.setPhone(user.getPhone());
        if (newPassword != null && !newPassword.isBlank()) {
            dbUser.setPassword(passwordEncoder.encode(newPassword));
        }
        try {
            userService.saveUserWithProfilePicture(dbUser, file);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", dbUser);
            return "profile/edit";
        }
        return "redirect:/profile";
    }
}
