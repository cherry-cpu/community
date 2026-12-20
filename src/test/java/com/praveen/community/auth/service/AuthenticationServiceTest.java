package com.praveen.community.auth.service;

import com.praveen.community.auth.dto.LoginRequest;
import com.praveen.community.auth.dto.RegisterRequest;
import com.praveen.community.auth.dto.TokenResponse;
import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.entity.UserRole;
import com.praveen.community.auth.repository.RefreshTokenRepository;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.community.repository.VillaRepository;
import com.praveen.community.tenant.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {
    @Mock
    private UserAccountRepository userRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private VillaRepository villaRepository;

    @AfterEach
    void clearTenantContext() {
        TenantContext.clear();
    }

    @Test
    void login_returnsTokens_whenCredentialsAndTenantAreValid() {
        UUID tenantId = UUID.randomUUID();
        UserAccount user = user(tenantId);
        LoginRequest request = new LoginRequest();
        request.setEmail("resident@example.test");
        request.setPassword("secret");
        TenantContext.setTenantId(tenantId);
        when(userRepository.findByTenantIdAndEmailIgnoreCase(tenantId, request.getEmail()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "hash")).thenReturn(true);
        when(jwtService.createAccessToken(user)).thenReturn("access-token");
        when(jwtService.getExpirationSeconds()).thenReturn(900L);
        when(refreshTokenRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        TokenResponse response = new AuthenticationService(
                userRepository, refreshTokenRepository, passwordEncoder, jwtService).login(request);

        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
    }

    @Test
    void login_rejectsInvalidPassword() {
        UUID tenantId = UUID.randomUUID();
        LoginRequest request = new LoginRequest();
        request.setEmail("resident@example.test");
        request.setPassword("wrong");
        TenantContext.setTenantId(tenantId);
        when(userRepository.findByTenantIdAndEmailIgnoreCase(tenantId, request.getEmail()))
                .thenReturn(Optional.of(user(tenantId)));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> new AuthenticationService(
                userRepository, refreshTokenRepository, passwordEncoder, jwtService).login(request));
    }

    @Test
    void login_returnsTokens_whenMobileNumberAndTenantAreValid() {
        UUID tenantId = UUID.randomUUID();
        UserAccount user = user(tenantId);
        user.setPhoneNumber("9000000004");
        LoginRequest request = new LoginRequest();
        request.setIdentifier("9000000004");
        request.setPassword("secret");
        TenantContext.setTenantId(tenantId);
        when(userRepository.findFirstByTenantIdAndPhoneNumber(tenantId, "9000000004"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "hash")).thenReturn(true);
        when(jwtService.createAccessToken(user)).thenReturn("access-token");
        when(jwtService.getExpirationSeconds()).thenReturn(900L);
        when(refreshTokenRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        TokenResponse response = new AuthenticationService(
                userRepository, refreshTokenRepository, passwordEncoder, jwtService).login(request);

        assertNotNull(response.getAccessToken());
        assertEquals(tenantId, response.getTenantId());
    }

    @Test
    void register_createsResidentAndIssuesTokens() {
        UUID tenantId = UUID.randomUUID();
        RegisterRequest request = new RegisterRequest();
        request.setFullName("New Resident");
        request.setEmail("new@community.com");
        request.setPhoneNumber("9876543210");
        request.setPassword("password123");
        TenantContext.setTenantId(tenantId);

        when(userRepository.existsByEmailIgnoreCase("new@community.com")).thenReturn(false);
        when(userRepository.existsByTenantIdAndPhoneNumber(tenantId, "9876543210")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(userRepository.save(any())).thenAnswer(invocation -> {
            UserAccount saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });
        when(jwtService.createAccessToken(any())).thenReturn("access-token");
        when(jwtService.getExpirationSeconds()).thenReturn(900L);
        when(refreshTokenRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        TokenResponse response = new AuthenticationService(
                userRepository, refreshTokenRepository, passwordEncoder, jwtService, villaRepository)
                .register(request);

        assertNotNull(response.getAccessToken());
        assertEquals(tenantId, response.getTenantId());
    }

    @Test
    void dataSqlBcryptHash_matchesDefaultPassword() {
        assertTrue(new BCryptPasswordEncoder().matches(
                "password",
                "$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG"));
    }

    private UserAccount user(UUID tenantId) {
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID());
        user.setTenantId(tenantId);
        user.setEmail("resident@example.test");
        user.setPasswordHash("hash");
        user.setRole(UserRole.RESIDENT);
        user.setEnabled(true);
        return user;
    }
}
