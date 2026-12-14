package com.example.approvaljwt.dto.request;

import com.example.approvaljwt.model.enums.RequestCategory;
import com.example.approvaljwt.model.enums.RequestPriority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record CreateRequestDto(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotNull RequestCategory category,
        @NotNull RequestPriority priority) {
}
