package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.*;
import edu.demo.edubackend.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final edu.demo.edubackend.repo.UserRepo userRepo;
    private final PasswordEncoder encoder;
    private final edu.demo.edubackend.security.JwtUtil jwt;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid edu.demo.edubackend.dto.LoginRequest req) {
        var user = userRepo.findByEmail(req.email()).orElse(null);
        if (user == null || !encoder.matches(req.password(), user.getPasswordHash())) {
            return ResponseEntity.status(401).body(Map.of("error","Invalid credentials"));
        }
        String token = jwt.generateToken(user.getEmail(), user.getRole());
        return ResponseEntity.ok(new LoginResponse(token, user.getRole(), user.getName()));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid edu.demo.edubackend.dto.RegisterRequest req) {
        // 检查邮箱是否已存在
        if (userRepo.findByEmail(req.email()).isPresent()) {
            return ResponseEntity.status(400).body(Map.of("error", "Email already exists"));
        }
        
        // 验证角色
        if (!req.role().equals("STUDENT") && !req.role().equals("TEACHER")) {
            return ResponseEntity.status(400).body(Map.of("error", "Invalid role"));
        }
        
        // 创建新用户
        var user = new User();
        user.setName(req.name());
        user.setEmail(req.email());
        user.setPasswordHash(encoder.encode(req.password()));
        user.setRole("ROLE_" + req.role());
        
        userRepo.save(user);
        
        return ResponseEntity.ok(new edu.demo.edubackend.dto.RegisterResponse(
            "User registered successfully",
            req.name(),
            req.email(), 
            req.role()
        ));
    }
}