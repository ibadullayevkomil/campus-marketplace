package com.campus.marketplace.controller;

import com.campus.marketplace.entity.User;
import com.campus.marketplace.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Ro'yxatdan o'tish
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String nickname = body.getOrDefault("nickname", username);
        String contactInfo = body.getOrDefault("contactInfo", "");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username va parol bo'sh bo'lmasligi kerak"));
        }
        if (userRepository.existsByUsername(username)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Bu username allaqachon band"));
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPasswordHash(password); // MVP uchun sodda
        user.setNickname(nickname.trim());
        user.setContactInfo(contactInfo.trim());
        user.setRole("USER");
        user.setStatus("ACTIVE");

        User saved = userRepository.save(user);
        saved.setPasswordHash(null); // Javobda parolni qaytarmaymiz
        return ResponseEntity.ok(saved);
    }

    // Tizimga kirish
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        return userRepository.findByUsername(username)
                .map(user -> {
                    if ("BANNED".equals(user.getStatus())) {
                        return ResponseEntity.status(403).body(Map.of("error", "Akkaunt bloklangan"));
                    }
                    if (!user.getPasswordHash().equals(password)) {
                        return ResponseEntity.status(401).body(Map.of("error", "Parol noto'g'ri"));
                    }
                    user.setPasswordHash(null);
                    return ResponseEntity.ok(user);
                })
                .orElse(ResponseEntity.status(404).body(Map.of("error", "Foydalanuvchi topilmadi")));
    }
}