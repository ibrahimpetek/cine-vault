package com.cinevault.cinevault_be.dtos.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginRequest {

    @NotBlank(message = "E-posta veya kullanıcı adı boş olamaz")
    private String identifier;

    @NotBlank(message = "Şifre boş olamaz")
    private String password;
    
}
