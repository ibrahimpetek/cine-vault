
package com.cinevault.cinevault_be.service;

import com.cinevault.cinevault_be.dtos.request.ForgotPasswordRequest;
import com.cinevault.cinevault_be.dtos.request.LoginRequest;
import com.cinevault.cinevault_be.dtos.request.RegisterRequest;
import com.cinevault.cinevault_be.dtos.request.ResetPasswordRequest;
import com.cinevault.cinevault_be.dtos.response.AuthResponse;
import com.cinevault.cinevault_be.dtos.response.UserResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse getCurrentUser(String usernameOrEmail);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);
}