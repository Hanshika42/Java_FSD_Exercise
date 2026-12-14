package com.example.approvaljwt.dto.request;

import com.example.approvaljwt.model.enums.HistoryAction;
import com.example.approvaljwt.model.enums.RequestStatus;
import java.time.Instant;

public record HistoryEntryResponseDto(
        HistoryAction action,
        RequestStatus fromStatus,
        RequestStatus toStatus,
        RequestActorDto performedBy,
        String remarks,
        Instant at) {
}
