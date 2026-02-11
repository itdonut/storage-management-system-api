package com.api.StorageManagement.StorageManagement.controller;

import com.api.StorageManagement.StorageManagement.dto.auth.LoginRequest;
import com.api.StorageManagement.StorageManagement.dto.auth.RefreshTokenRequest;
import com.api.StorageManagement.StorageManagement.dto.auth.TokenResponse;
import com.api.StorageManagement.StorageManagement.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }
}
