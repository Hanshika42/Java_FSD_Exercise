package com.example.approvaljwt.dto.request;

import java.time.Instant;
import java.util.List;

import com.example.approvaljwt.model.enums.RequestCategory;
import com.example.approvaljwt.model.enums.RequestPriority;
import com.example.approvaljwt.model.enums.RequestStatus;


public record RequestResponseDto(
        String id,
        String requestNo,
        String title,
        String description,
        RequestCategory category,
        RequestPriority priority,
        RequestStatus status,
        RequestActorDto createdBy,
        RequestActorDto assignedReviewer,
        Instant submittedAt,
        SlaResponseDto sla,
        Instant escalatedAt,
        DecisionResponseDto decision,
        Instant closedAt,
        Boolean archived,
        Instant archivedAt,
        Boolean deleted,
        Instant deletedAt,
        List<HistoryEntryResponseDto> history,
        Instant createdAt,
        Instant updatedAt,
        Long version) {
}
