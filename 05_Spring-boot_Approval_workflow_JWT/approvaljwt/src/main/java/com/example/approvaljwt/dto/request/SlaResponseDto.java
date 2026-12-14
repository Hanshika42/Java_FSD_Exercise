package com.example.approvaljwt.dto.request;

import java.time.Instant;

public record SlaResponseDto(
        Instant dueAt,
        Boolean breached,
        Instant breachedAt) {
}
