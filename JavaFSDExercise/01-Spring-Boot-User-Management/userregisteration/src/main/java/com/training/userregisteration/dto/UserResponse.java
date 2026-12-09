package com.training.userregisteration.dto;
import com.training.userregisteration.model.Status;

public record UserResponse(
        String id,
        String firstName,
        String lastName,
        String email,
        String mobileNumber,
        Status status
) {
}

