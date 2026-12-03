package com.recoia.user_service.controller;

import java.util.HashSet;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.recoia.user_service.dto.LoginRequest;
import com.recoia.user_service.dto.RegisterRequest;
import com.recoia.user_service.model.User;
import com.recoia.user_service.repository.UserRepository;
import com.recoia.user_service.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email déjà utilisé"));
        }
        User user = new User();
        user.setNom(req.nom());
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole("STUDENT");
        user.setInterets(req.interets() != null ? req.interets() : new HashSet<>());
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Inscription réussie"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        return userRepository.findByEmail(req.email())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword()))
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(Map.of(
                        "token", jwtService.generateToken(u.getId(), u.getEmail(), u.getRole()),
                        "nom", u.getNom(),
                        "role", u.getRole(),
                        "interets", new java.util.ArrayList<>(u.getInterets()))))
                .orElse(ResponseEntity.status(401).body(Map.of("message", "Email ou mot de passe incorrect")));
    }
}