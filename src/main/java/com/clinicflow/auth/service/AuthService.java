package com.clinicflow.auth.service;

import com.clinicflow.auth.dto.AuthResponse;
import com.clinicflow.auth.dto.LoginRequest;
import com.clinicflow.auth.dto.RefreshTokenRequest;
import com.clinicflow.auth.dto.RegisterRequest;
import com.clinicflow.auth.entity.RefreshToken;
import com.clinicflow.auth.repository.RefreshTokenRepository;
import com.clinicflow.exception.BusinessException;
import com.clinicflow.security.JwtService;
import com.clinicflow.tenant.dto.TenantResponse;
import com.clinicflow.tenant.service.TenantService;
import com.clinicflow.user.dto.UserResponse;
import com.clinicflow.user.entity.User;
import com.clinicflow.user.entity.UserRole;
import com.clinicflow.user.repository.UserRepository;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final TenantService tenantService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshExpirationSeconds;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            TenantService tenantService,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenRepository refreshTokenRepository,
            @Value("${clinicflow.security.refresh-token-expiration-seconds}") long refreshExpirationSeconds
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.tenantService = tenantService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshExpirationSeconds = refreshExpirationSeconds;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessException("E-mail já cadastrado");
        }
        var tenant = tenantService.create(request.clinicName());
        var user = new User();
        user.setTenant(tenant);
        user.setName(request.name());
        user.setEmail(request.email().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.ADMIN);
        user.setActive(true);
        userRepository.save(user);
        return responseFor(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        var user = userRepository.findByEmailIgnoreCase(request.email())
                .filter(User::isActive)
                .filter(candidate -> candidate.getTenant().isActive())
                .orElseThrow(() -> new BusinessException("Credenciais inválidas"));
        return responseFor(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        var refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BusinessException("Refresh token inválido"));
        if (!refreshToken.isValid() || !refreshToken.getUser().isActive()) {
            throw new BusinessException("Refresh token expirado ou revogado");
        }
        return responseFor(refreshToken.getUser());
    }

    private AuthResponse responseFor(User user) {
        refreshTokenRepository.deleteByUser(user);
        var refresh = new RefreshToken();
        refresh.setUser(user);
        refresh.setToken(UUID.randomUUID().toString() + "." + UUID.randomUUID());
        refresh.setExpiresAt(OffsetDateTime.now().plusSeconds(refreshExpirationSeconds));
        refreshTokenRepository.save(refresh);

        return new AuthResponse(
                jwtService.generate(user),
                refresh.getToken(),
                "Bearer",
                jwtService.expirationSeconds(),
                UserResponse.from(user),
                TenantResponse.from(user.getTenant())
        );
    }
}
