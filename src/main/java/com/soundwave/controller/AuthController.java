package com.soundwave.controller;

import com.soundwave.model.User;
import com.soundwave.repository.UserRepository;
import com.soundwave.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(defaultValue = "") String username) {

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email ya registrado"));
        }
        User user = User.builder()
                .email(email)
                .username(username.isEmpty() ? email.split("@")[0] : username)
                .password(passwordEncoder.encode(password))
                .build();
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("token", jwtService.generateToken(email)));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestParam String email,
            @RequestParam String password) {

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> userRepository.findByUsername(email).orElse(null));

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales incorrectas"));
        }
        return ResponseEntity.ok(Map.of("token", jwtService.generateToken(user.getEmail())));
    }
}
