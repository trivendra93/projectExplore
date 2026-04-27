package com.exploreeasy.controller;


import com.exploreeasy.service.AuthService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest req) {
        Map<String, Object> response = authService.register(
                req.getName(), req.getEmail(), req.getPassword(),
                req.getBudgetRange(), req.getInterests());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest req) {
        Map<String, Object> response = authService.login(req.getEmail(), req.getPassword());
        return ResponseEntity.ok(response);
    }

    @Data
    static class RegisterRequest {
        private String name;
        private String email;
        private String password;
        private String budgetRange;
        private String interests;
    }

    @Data
    static class LoginRequest {
        private String email;
        private String password;
    }
}