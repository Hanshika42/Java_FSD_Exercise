package com.training.approvalworkflow.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignReviewerDto(
        @NotBlank String reviewerUserId
) {}
