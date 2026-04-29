package com.transport.service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.transport.entity.User;
import com.transport.repository.UserRepository;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Chemin absolu pour "images" à la racine du projet
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + File.separator + "images";

    public User registerLyceen(User user, MultipartFile file) throws IOException {
        System.out.println(">>> [SERVICE] Appel de registerLyceen pour " + user.getUsername());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.getRoles().add("ROLE_LYCEEN");

        handleProfilePictureUpload(user, file);
        User saved = userRepository.save(user);
        System.out.println(">>> [SERVICE] Utilisateur enregistré en BDD : " + saved.getId());
        return saved;
    }

    public User saveUserWithProfilePicture(User user, MultipartFile file) throws IOException {
        handleProfilePictureUpload(user, file);
        return userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public long countLyceens() {
        return userRepository.countUsersByRole("ROLE_LYCEEN");
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    // Récupérer un utilisateur par son id
    public User findById(Long id) {
        Optional<User> optionalUser = userRepository.findById(id);
        return optionalUser.orElse(null);
    }

    // Sauvegarder ou mettre à jour un utilisateur
    public User save(User user) {
        return userRepository.save(user);
    }

    // Supprimer un utilisateur par son id
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    private void handleProfilePictureUpload(User user, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return;
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new IOException("Nom de fichier invalide");
        }

        String ext = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ext.equals("jpg") && !ext.equals("jpeg") && !ext.equals("png")) {
            throw new IOException("Type de fichier non autorisé");
        }

        String filename = UUID.randomUUID() + "." + ext;
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File dest = new File(dir, filename);
        file.transferTo(dest);
        user.setProfilePicture("/images/" + filename);
    }
}
