package com.example.approvaljwt.dto.auth;

import com.example.approvaljwt.dto.user.UserResponseDto;

public record LoginResponseDto(UserResponseDto user) {
}
