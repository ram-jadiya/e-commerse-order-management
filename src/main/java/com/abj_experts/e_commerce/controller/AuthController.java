package com.abj_experts.e_commerce.controller;

import com.abj_experts.e_commerce.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Generate JWT tokens for testing")
public class AuthController {

    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/token")
    @Operation(summary = "Generate JWT token", description = "Generate a test JWT token with specified role")
    public ResponseEntity<Map<String, String>> generateToken(
            @RequestParam(defaultValue = "testuser") String username,
            @RequestParam(defaultValue = "USER") String role) {

        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase();
        String token = jwtTokenProvider.generateToken(username, List.of(roleWithPrefix));

        return ResponseEntity.ok(Map.of(
                "token", token,
                "type", "Bearer",
                "username", username,
                "role", roleWithPrefix
        ));
    }

    @GetMapping("/token/admin")
    @Operation(summary = "Generate Admin token", description = "Quick endpoint to get an admin token")
    public ResponseEntity<Map<String, String>> getAdminToken() {
        String token = jwtTokenProvider.generateToken("admin", List.of("ROLE_ADMIN"));
        return ResponseEntity.ok(Map.of("token", token, "type", "Bearer"));
    }

    @GetMapping("/token/user")
    @Operation(summary = "Generate User token", description = "Quick endpoint to get a user token")
    public ResponseEntity<Map<String, String>> getUserToken() {
        String token = jwtTokenProvider.generateToken("user", List.of("ROLE_USER"));
        return ResponseEntity.ok(Map.of("token", token, "type", "Bearer"));
    }
}
