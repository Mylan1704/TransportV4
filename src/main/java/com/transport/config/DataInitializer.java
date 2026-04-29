package com.transport.config;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.transport.entity.User;
import com.transport.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("Mylan") == null) {
            User admin = new User();
            admin.setUsername("Mylan");
            admin.setPassword(passwordEncoder.encode("motdepasse"));
            admin.setFirstName("Mylan");
            admin.setLastName("Aro");
            admin.setProfilePicture(null);
            Set<String> roles = new HashSet<>();
            roles.add("ROLE_ADMIN");
            admin.setRoles(roles);
            userRepository.save(admin);
            System.out.println("Admin bootstrap created: Mylan");
        }
    }
}
