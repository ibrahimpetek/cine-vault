package com.cinevault.cinevault_be.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    @NotBlank(message = "JWT_SECRET tanımlanmalı")
    @Size(min = 32, message = "JWT_SECRET en az 32 karakter olmalı")
    private String secret;

    @Positive(message = "JWT_EXPIRATION_MS pozitif olmalı")
    private long expirationMs = 86400000L;
}