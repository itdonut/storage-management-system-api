package com.api.StorageManagement.StorageManagement.service;

import com.api.StorageManagement.StorageManagement.config.JwtProperties;
import com.api.StorageManagement.StorageManagement.dto.auth.LoginRequest;
import com.api.StorageManagement.StorageManagement.dto.auth.RefreshTokenRequest;
import com.api.StorageManagement.StorageManagement.dto.auth.TokenResponse;
import com.api.StorageManagement.StorageManagement.entity.RefreshToken;
import com.api.StorageManagement.StorageManagement.entity.User;
import com.api.StorageManagement.StorageManagement.exception.ResourceNotFoundException;
import com.api.StorageManagement.StorageManagement.repository.RefreshTokenRepository;
import com.api.StorageManagement.StorageManagement.repository.UserRepository;
import com.api.StorageManagement.StorageManagement.security.CustomUserDetails;
import com.api.StorageManagement.StorageManagement.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtProperties jwtProperties;

    @Transactional
    public TokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(), request.getPassword()));

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String accessToken = tokenProvider.generateAccessToken(authentication);
        String refreshTokenStr = createRefreshToken(userDetails.getId());

        return TokenResponse.of(accessToken, refreshTokenStr,
                jwtProperties.getAccessExpirationMs() / 1000);
    }

    @Transactional
    public TokenResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid refresh token"));

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new ResourceNotFoundException("Refresh token has expired. Please login again.");
        }

        User user = refreshToken.getUser();
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String newAccessToken = tokenProvider.generateAccessToken(userDetails);

        // Rotate refresh token
        refreshTokenRepository.delete(refreshToken);
        String newRefreshToken = createRefreshToken(user.getId());

        return TokenResponse.of(newAccessToken, newRefreshToken,
                jwtProperties.getAccessExpirationMs() / 1000);
    }

    private String createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Delete existing refresh tokens for this user
        refreshTokenRepository.deleteByUserId(userId);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiryDate(LocalDateTime.now().plusSeconds(
                        jwtProperties.getRefreshExpirationMs() / 1000))
                .build();

        return refreshTokenRepository.save(refreshToken).getToken();
    }
}
