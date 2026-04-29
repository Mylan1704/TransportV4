package com.transport.controller;

import java.io.IOException;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.google.zxing.WriterException;
import com.transport.entity.User;
import com.transport.repository.UserRepository;
import com.transport.util.QRCodeUtil;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/profile")
    public String userProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) throws WriterException, IOException {
        User user = userRepository.findByUsername(userDetails.getUsername());
        model.addAttribute("user", user);

        String qrContent = "Profil de: " + user.getUsername() + " (" + user.getFirstName() + " " + user.getLastName() + ")";
        String qrCodeBase64 = QRCodeUtil.generateQRCodeImage(qrContent, 200, 200);
        model.addAttribute("qrCode", qrCodeBase64);

        return "profile";
    }
}