package com.exploreeasy.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// ── Request DTOs ────────────────────────────────────────────

class RegisterRequest {
    public String name;
    public String email;
    public String password;
    public String budgetRange;
    public String interests;
}

class LoginRequest {
    public String email;
    public String password;
}

// ── Response DTOs ───────────────────────────────────────────

@Data @Builder @NoArgsConstructor @AllArgsConstructor
class AuthResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String name;
    private String email;
    private String role;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
class UserDTO {
    private Long id;
    private String name;
    private String email;
    private String budgetRange;
    private String interests;
    private String profilePic;
    private String role;
}
