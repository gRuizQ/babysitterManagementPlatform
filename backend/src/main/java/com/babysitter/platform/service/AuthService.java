package com.babysitter.platform.service;

import com.babysitter.platform.dto.auth.AuthDtos;
import com.babysitter.platform.exception.ApiExceptions.BusinessException;
import com.babysitter.platform.model.BabysitterProfile;
import com.babysitter.platform.model.FamilyProfile;
import com.babysitter.platform.model.RefreshToken;
import com.babysitter.platform.model.User;
import com.babysitter.platform.model.UserRole;
import com.babysitter.platform.repository.BabysitterProfileRepository;
import com.babysitter.platform.repository.FamilyProfileRepository;
import com.babysitter.platform.repository.RefreshTokenRepository;
import com.babysitter.platform.repository.UserRepository;
import com.babysitter.platform.security.JwtProperties;
import com.babysitter.platform.security.JwtService;
import com.babysitter.platform.security.JwtUserPrincipal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final FamilyProfileRepository familyProfileRepository;
    private final BabysitterProfileRepository babysitterProfileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessException("Email is already registered");
        }

        User user = userRepository.save(User.builder()
            .fullName(request.fullName())
            .email(request.email().trim().toLowerCase())
            .password(passwordEncoder.encode(request.password()))
            .phoneNumber(request.phoneNumber())
            .role(request.role())
            .active(true)
            .build());

        createDefaultProfile(user);
        return issueTokens(user);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
            .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        return issueTokens(user);
    }

    public AuthDtos.AuthResponse refresh(AuthDtos.RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenAndRevokedFalse(request.refreshToken())
            .orElseThrow(() -> new BadCredentialsException("Refresh token is invalid"));

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            refreshToken.setRevoked(true);
            refreshTokenRepository.save(refreshToken);
            throw new BadCredentialsException("Refresh token has expired");
        }

        User user = userRepository.findById(refreshToken.getUserId())
            .orElseThrow(() -> new BadCredentialsException("Refresh token owner not found"));

        return issueTokens(user);
    }

    private void createDefaultProfile(User user) {
        if (user.getRole() == UserRole.FAMILY) {
            familyProfileRepository.save(FamilyProfile.builder()
                .userId(user.getId())
                .responsiblePersonName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .build());
        }
        if (user.getRole() == UserRole.BABYSITTER) {
            babysitterProfileRepository.save(BabysitterProfile.builder()
                .userId(user.getId())
                .approved(false)
                .averageRating(0)
                .build());
        }
    }

    private AuthDtos.AuthResponse issueTokens(User user) {
        JwtUserPrincipal principal = new JwtUserPrincipal(user);
        String refreshTokenValue = UUID.randomUUID().toString();
        refreshTokenRepository.save(RefreshToken.builder()
            .userId(user.getId())
            .token(refreshTokenValue)
            .createdAt(Instant.now())
            .expiresAt(Instant.now().plus(jwtProperties.refreshTokenExpirationDays(), ChronoUnit.DAYS))
            .revoked(false)
            .build());
        return new AuthDtos.AuthResponse(
            jwtService.generateToken(principal),
            refreshTokenValue,
            user.getRole(),
            user.getFullName(),
            user.getId()
        );
    }
}
