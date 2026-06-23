package com.babysitter.platform.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.babysitter.platform.dto.auth.AuthDtos;
import com.babysitter.platform.exception.ApiExceptions.BusinessException;
import com.babysitter.platform.model.User;
import com.babysitter.platform.model.UserRole;
import com.babysitter.platform.repository.BabysitterProfileRepository;
import com.babysitter.platform.repository.FamilyProfileRepository;
import com.babysitter.platform.repository.RefreshTokenRepository;
import com.babysitter.platform.repository.UserRepository;
import com.babysitter.platform.security.JwtProperties;
import com.babysitter.platform.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private FamilyProfileRepository familyProfileRepository;
    @Mock
    private BabysitterProfileRepository babysitterProfileRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
            userRepository,
            familyProfileRepository,
            babysitterProfileRepository,
            refreshTokenRepository,
            passwordEncoder,
            jwtService,
            new JwtProperties("ChangeThisSecretKeyForJwtSigningAndMakeItLongEnough123456", 60, 7)
        );
    }

    @Test
    void registerCreatesUserAndReturnsToken() {
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest("Ana", "ana@email.com", "Password123!", "+351999", UserRole.FAMILY);
        User savedUser = User.builder().id("user-1").fullName("Ana").email("ana@email.com").role(UserRole.FAMILY).active(true).password("hashed").build();

        when(userRepository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        AuthDtos.AuthResponse response = authService.register(request);

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.role()).isEqualTo(UserRole.FAMILY);
        assertThat(response.userId()).isEqualTo("user-1");
    }

    @Test
    void registerRejectsDuplicateEmail() {
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest("Ana", "ana@email.com", "Password123!", "+351999", UserRole.FAMILY);
        when(userRepository.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("already registered");
    }
}
