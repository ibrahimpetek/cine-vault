package com.cinevault.cinevault_be.dtos.response;

import com.cinevault.cinevault_be.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class UserResponse {

    private final Long id;
    private final String username;
    private final String email;
    private final String profilePhotoUrl;
    private final Role role;
    
}
