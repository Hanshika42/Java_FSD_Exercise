package com.training.approvalworkflow.dto;

import java.time.Instant;

import com.training.approvalworkflow.enums.RequestCategory;
import com.training.approvalworkflow.enums.RequestPriority;
import com.training.approvalworkflow.enums.RequestStatus;

public record RequestResponseDto(
        String id,
        String requestNo,
        String title,
        String description,
        RequestCategory category,
        RequestPriority priority,
        RequestStatus status,
        String createdByName,
        String assignedReviewerName,
        Instant submittedAt,
        Instant createdAt,
        Instant updatedAt
) {}