package com.example.approvaljwt.dto.request;

import com.example.approvaljwt.model.enums.RequestCategory;
import com.example.approvaljwt.model.enums.RequestPriority;
import com.example.approvaljwt.model.enums.RequestStatus;


public record RequestSearchDto(
        RequestStatus status,
        RequestPriority priority,
        RequestCategory category,
        String createdByUserId,
        String assignedReviewerId,
        Integer page,
        Integer size) {
}
