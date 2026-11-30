package com.cinevault.cinevault_be.service.impl;

import com.cinevault.cinevault_be.dtos.request.ForgotPasswordRequest;
import com.cinevault.cinevault_be.dtos.request.LoginRequest;
import com.cinevault.cinevault_be.dtos.request.RegisterRequest;
import com.cinevault.cinevault_be.dtos.request.ResetPasswordRequest;
import com.cinevault.cinevault_be.dtos.response.AuthResponse;
import com.cinevault.cinevault_be.dtos.response.UserResponse;
import com.cinevault.cinevault_be.entity.User;
import com.cinevault.cinevault_be.exceptions.BusinessRuleException;
import com.cinevault.cinevault_be.exceptions.DuplicateResourceException;
import com.cinevault.cinevault_be.exceptions.InvalidCredentialsException;
import com.cinevault.cinevault_be.exceptions.ResourceNotFoundException;
import com.cinevault.cinevault_be.mapper.UserMapper;
import com.cinevault.cinevault_be.repository.UserRepository;
import com.cinevault.cinevault_be.security.JwtService;
import com.cinevault.cinevault_be.security.TokenHasher;
import com.cinevault.cinevault_be.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.dev.log-reset-token:false}")
    private boolean logResetToken;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Bu kullanıcı adı zaten kullanımda");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Bu e-posta adresi zaten kullanımda");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = userMapper.toEntity(request, encodedPassword);
        User saved = userRepository.save(user);

        String token = generateTokenForUser(saved);
        return userMapper.toAuthResponse(token, saved);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = findActiveUser(request.getIdentifier())
                .orElseThrow(() -> new InvalidCredentialsException("Geçersiz kullanıcı bilgileri veya şifre"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Geçersiz kullanıcı bilgileri veya şifre");
        }

        String token = generateTokenForUser(user);
        return userMapper.toAuthResponse(token, user);
    }

    @Override
    public UserResponse getCurrentUser(String usernameOrEmail) {
        User user = findActiveUser(usernameOrEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + usernameOrEmail));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.getEmail())
                .filter(user -> !user.isDeleted())
                .ifPresent(user -> {
                    String rawToken = TokenHasher.generateToken();

                    user.setResetToken(TokenHasher.sha256Hex(rawToken));
                    user.setResetTokenExpiry(Instant.now().plus(30, ChronoUnit.MINUTES));
                    userRepository.save(user);

                    if (logResetToken) {
                        log.info("[DEV] RESET-TOKEN user={} token={}", user.getUsername(), rawToken);
                    }
                });
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String tokenHash = TokenHasher.sha256Hex(request.getToken());

        User user = userRepository.findByResetToken(tokenHash)
                .filter(u -> !u.isDeleted())
                .orElseThrow(() -> new BusinessRuleException("Geçersiz şifre sıfırlama kodu"));

        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(Instant.now())) {
            throw new BusinessRuleException("Şifre sıfırlama kodunun süresi dolmuş");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }

    private Optional<User> findActiveUser(String identifier) {
        return userRepository.findByUsername(identifier)
                .filter(u -> !u.isDeleted())
                .or(() -> userRepository.findByEmail(identifier).filter(u -> !u.isDeleted()));
    }

    private String generateTokenForUser(User user) {
        String roleName = user.getRole() != null ? user.getRole().name() : "USER";
        String authority = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPasswordHash())
                .authorities(List.of(new SimpleGrantedAuthority(authority)))
                .build();

        return jwtService.generateToken(userDetails);
    }
}