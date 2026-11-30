package com.cinevault.cinevault_be.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
public class ResetPasswordRequest {

    @NotBlank(message = "Sıfırlama kodu boş olamaz")
    private String token;

    @NotBlank(message = "Yeni şifre boş olamaz")
    @Size(min = 8, max = 100, message = "Şifre 8-100 karakter olmalıdır")
    private String newPassword;
    
}