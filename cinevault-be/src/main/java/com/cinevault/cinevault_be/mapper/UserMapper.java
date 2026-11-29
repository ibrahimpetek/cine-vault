package com.cinevault.cinevault_be.mapper;

import com.cinevault.cinevault_be.dtos.request.RegisterRequest;
import com.cinevault.cinevault_be.dtos.response.AuthResponse;
import com.cinevault.cinevault_be.dtos.response.UserResponse;
import com.cinevault.cinevault_be.entity.User;
import com.cinevault.cinevault_be.enums.Role;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(RegisterRequest request, String encodedPassword) {
        if (request == null) {
            return null;
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(encodedPassword);
        user.setRole(Role.ROLE_USER);
        return user;
    }

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .profilePhotoUrl(user.getProfilePhotoUrl())
                .role(user.getRole())
                .build();
    }

    public AuthResponse toAuthResponse(String token, User user) {
        return AuthResponse.builder()
                .token(token)
                .user(toResponse(user))
                .build();
    }
}
