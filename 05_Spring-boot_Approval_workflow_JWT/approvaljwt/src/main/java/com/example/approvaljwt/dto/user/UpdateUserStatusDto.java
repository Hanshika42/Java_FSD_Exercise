package com.example.approvaljwt.dto.user;

import jakarta.validation.constraints.NotNull;


public record UpdateUserStatusDto(@NotNull Boolean active) {
}
