package com.example.approvaljwt.dto.user;

import com.example.approvaljwt.model.enums.Role;


public record UserResponseDto(
        String id,
        String name,
        String email,
        Role role,
        boolean active,
        int activeRequestCount) {
}
