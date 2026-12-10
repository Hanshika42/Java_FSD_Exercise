
package com.training.approvalworkflow.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.training.approvalworkflow.common.ApiResponse;

import com.training.approvalworkflow.dto.AssignReviewerDto;
import com.training.approvalworkflow.dto.CreateRequestDto;
import com.training.approvalworkflow.dto.RequestDecisionDto;
import com.training.approvalworkflow.dto.RequestResponseDto;
import com.training.approvalworkflow.dto.SubmitRequestDto;

import com.training.approvalworkflow.service.RequestService;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    // CREATE REQUEST
    @PostMapping
    public ApiResponse<RequestResponseDto> createRequest(
            @Valid @RequestBody CreateRequestDto dto) {

        return new ApiResponse<>(
                true,
                "Request created successfully",
                requestService.createRequest(dto),
                Instant.now()
        );
    }

    // GET ALL REQUESTS
    @GetMapping
    public ApiResponse<List<RequestResponseDto>> getAllRequests() {

        return new ApiResponse<>(
                true,
                "Requests retrieved successfully",
                requestService.getAllRequests(),
                Instant.now()
        );
    }

    // GET REQUEST BY ID
    @GetMapping("/{id}")
    public ApiResponse<RequestResponseDto> getRequestById(
            @PathVariable String id) {

        return new ApiResponse<>(
                true,
                "Request retrieved successfully",
                requestService.getRequestById(id),
                Instant.now()
        );
    }

    // GET REQUESTS BY USER
    @GetMapping("/user/{userId}")
    public ApiResponse<List<RequestResponseDto>> getRequestsByUser(
            @PathVariable String userId) {

        return new ApiResponse<>(
                true,
                "User requests retrieved successfully",
                requestService.getRequestsByUser(userId),
                Instant.now()
        );
    }

    // SUBMIT REQUEST
    @PatchMapping("/{id}/submit")
    public ApiResponse<RequestResponseDto> submitRequest(
            @PathVariable String id,
            @RequestBody SubmitRequestDto dto) {

        return new ApiResponse<>(
                true,
                "Request submitted successfully",
                requestService.submitRequest(id, dto),
                Instant.now()
        );
    }

    // ASSIGN REVIEWER
    @PatchMapping("/{id}/assign-reviewer")
    public ApiResponse<RequestResponseDto> assignReviewer(
            @PathVariable String id,
            @Valid @RequestBody AssignReviewerDto dto) {

        return new ApiResponse<>(
                true,
                "Reviewer assigned successfully",
                requestService.assignReviewer(id, dto),
                Instant.now()
        );
    }

    // APPROVE REQUEST
    @PatchMapping("/{id}/approve")
    public ApiResponse<RequestResponseDto> approveRequest(
            @PathVariable String id,
            @Valid @RequestBody RequestDecisionDto dto) {

        return new ApiResponse<>(
                true,
                "Request approved successfully",
                requestService.approveRequest(id, dto),
                Instant.now()
        );
    }

    // REJECT REQUEST
    @PatchMapping("/{id}/reject")
    public ApiResponse<RequestResponseDto> rejectRequest(
            @PathVariable String id,
            @Valid @RequestBody RequestDecisionDto dto) {

        return new ApiResponse<>(
                true,
                "Request rejected successfully",
                requestService.rejectRequest(id, dto),
                Instant.now()
        );
    }
}
