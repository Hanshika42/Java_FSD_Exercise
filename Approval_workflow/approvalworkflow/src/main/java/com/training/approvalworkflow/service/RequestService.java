
package com.training.approvalworkflow.service;

import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.training.approvalworkflow.common.exception.BadRequestException;
import com.training.approvalworkflow.common.exception.ConflictException;
import com.training.approvalworkflow.common.exception.ResourceNotFoundException;

import com.training.approvalworkflow.dto.AssignReviewerDto;
import com.training.approvalworkflow.dto.CreateRequestDto;
import com.training.approvalworkflow.dto.RequestDecisionDto;
import com.training.approvalworkflow.dto.RequestResponseDto;
import com.training.approvalworkflow.dto.SubmitRequestDto;

import com.training.approvalworkflow.enums.RequestStatus;
import com.training.approvalworkflow.enums.Role;

import com.training.approvalworkflow.model.ApprovalRequest;
import com.training.approvalworkflow.model.User;

import com.training.approvalworkflow.repository.RequestRepository;
import com.training.approvalworkflow.repository.UserRepository;

@Service
public class RequestService {

    private final RequestRepository requestRepository;
    private final UserRepository userRepository;

    public RequestService(
            RequestRepository requestRepository,
            UserRepository userRepository) {

        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
    }

    // CREATE REQUEST
    public RequestResponseDto createRequest(CreateRequestDto dto) {

        User creator = userRepository.findById(dto.createdByUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Creator not found"));

        if (!creator.isActive()) {
            throw new BadRequestException(
                    "Inactive users cannot create requests");
        }

        Instant now = Instant.now();

        ApprovalRequest request = new ApprovalRequest();

        request.setRequestNo(
                "REQ-" + Year.now().getValue() + "-"
                + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase());

        request.setTitle(dto.title());
        request.setDescription(dto.description());
        request.setCategory(dto.category());
        request.setPriority(dto.priority());
        request.setStatus(RequestStatus.DRAFT);

        ApprovalRequest.UserSnapshot creatorSnapshot =
                new ApprovalRequest.UserSnapshot();

        creatorSnapshot.setUserId(creator.getId());
        creatorSnapshot.setName(creator.getName());

        request.setCreatedBy(creatorSnapshot);

        request.setCreatedAt(now);
        request.setUpdatedAt(now);
        request.setArchived(false);
        request.setDeleted(false);

        addHistory(
                request,
                "CREATED",
                null,
                RequestStatus.DRAFT,
                createActor(creator),
                "Request created"
        );

        ApprovalRequest savedRequest = requestRepository.save(request);

        creator.setActiveRequestCount(
                creator.getActiveRequestCount() + 1);

        userRepository.save(creator);

        return convertToDto(savedRequest);
    }

    // GET ALL REQUESTS
    public List<RequestResponseDto> getAllRequests() {

        return requestRepository.findAll()
                .stream()
                .filter(request -> !request.isDeleted())
                .map(this::convertToDto)
                .toList();
    }

    // GET REQUEST BY ID
    public RequestResponseDto getRequestById(String id) {

        ApprovalRequest request = findRequestById(id);

        if (request.isDeleted()) {
            throw new ResourceNotFoundException("Request not found");
        }

        return convertToDto(request);
    }

    // FIND REQUEST ENTITY
    public ApprovalRequest findRequestById(String id) {

        return requestRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Request not found"));
    }

    // GET REQUESTS BY USER
    public List<RequestResponseDto> getRequestsByUser(String userId) {

        userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return requestRepository
                .findByCreatedByUserIdAndDeletedFalse(userId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // SUBMIT REQUEST
    public RequestResponseDto submitRequest(
            String requestId,
            SubmitRequestDto dto) {

        ApprovalRequest request = findRequestById(requestId);

        if (request.isDeleted()) {
            throw new ResourceNotFoundException("Request not found");
        }

        if (request.getStatus() != RequestStatus.DRAFT) {
            throw new ConflictException(
                    "Only draft requests can be submitted");
        }

        Instant now = Instant.now();

        request.setStatus(RequestStatus.PENDING);
        request.setSubmittedAt(now);
        request.setUpdatedAt(now);

        addHistory(
                request,
                "SUBMITTED",
                RequestStatus.DRAFT,
                RequestStatus.PENDING,
                null,
                dto.remarks()
        );

        return convertToDto(requestRepository.save(request));
    }

    // ASSIGN REVIEWER
    public RequestResponseDto assignReviewer(
            String requestId,
            AssignReviewerDto dto) {

        ApprovalRequest request = findRequestById(requestId);

        if (request.isDeleted()) {
            throw new ResourceNotFoundException("Request not found");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ConflictException(
                    "Reviewer can only be assigned to pending requests");
        }

        User reviewer = userRepository.findById(dto.reviewerUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Reviewer not found"));

        if (!reviewer.isActive()) {
            throw new BadRequestException("Reviewer account is inactive");
        }

        if (reviewer.getRole() != Role.REVIEWER
                && reviewer.getRole() != Role.ADMIN) {

            throw new BadRequestException(
                    "Selected user is not an authorized reviewer");
        }

        Instant now = Instant.now();

        ApprovalRequest.UserSnapshot reviewerSnapshot =
                new ApprovalRequest.UserSnapshot();

        reviewerSnapshot.setUserId(reviewer.getId());
        reviewerSnapshot.setName(reviewer.getName());

        request.setAssignedReviewer(reviewerSnapshot);
        request.setUpdatedAt(now);

        addHistory(
                request,
                "REVIEWER_ASSIGNED",
                request.getStatus(),
                request.getStatus(),
                createActor(reviewer),
                "Reviewer assigned: " + reviewer.getName()
        );

        return convertToDto(requestRepository.save(request));
    }

    // APPROVE REQUEST
    public RequestResponseDto approveRequest(
            String requestId,
            RequestDecisionDto dto) {

        return decideRequest(
                requestId,
                dto,
                RequestStatus.APPROVED
        );
    }

    // REJECT REQUEST
    public RequestResponseDto rejectRequest(
            String requestId,
            RequestDecisionDto dto) {

        if (dto.reason() == null || dto.reason().isBlank()) {
            throw new BadRequestException(
                    "A reason is required when rejecting a request");
        }

        return decideRequest(
                requestId,
                dto,
                RequestStatus.REJECTED
        );
    }

    // COMMON APPROVAL / REJECTION LOGIC
    private RequestResponseDto decideRequest(
            String requestId,
            RequestDecisionDto dto,
            RequestStatus outcome) {

        ApprovalRequest request = findRequestById(requestId);

        if (request.isDeleted()) {
            throw new ResourceNotFoundException("Request not found");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ConflictException(
                    "Only pending requests can be decided");
        }

        if (request.getAssignedReviewer() == null) {
            throw new BadRequestException(
                    "No reviewer has been assigned to this request");
        }

        User reviewer = userRepository.findById(dto.reviewerUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Reviewer not found"));

        if (!reviewer.isActive()) {
            throw new BadRequestException("Reviewer account is inactive");
        }

        if (reviewer.getRole() != Role.REVIEWER
                && reviewer.getRole() != Role.ADMIN) {

            throw new BadRequestException(
                    "User is not authorized to make this decision");
        }

        boolean isAdmin = reviewer.getRole() == Role.ADMIN;

        boolean isAssignedReviewer = reviewer.getId().equals(
                request.getAssignedReviewer().getUserId());

        if (!isAdmin && !isAssignedReviewer) {
            throw new BadRequestException(
                    "Only the assigned reviewer or an admin can decide this request");
        }

        Instant now = Instant.now();

        ApprovalRequest.Decision decision =
                new ApprovalRequest.Decision();

        decision.setOutcome(outcome.name());
        decision.setBy(createActor(reviewer));
        decision.setReason(dto.reason());
        decision.setAt(now);

        request.setDecision(decision);
        request.setStatus(outcome);
        request.setUpdatedAt(now);

        addHistory(
                request,
                outcome.name(),
                RequestStatus.PENDING,
                outcome,
                createActor(reviewer),
                dto.reason()
        );

        // Update creator's active request count
        if (request.getCreatedBy() != null) {

            userRepository.findById(
                    request.getCreatedBy().getUserId()
            ).ifPresent(creator -> {

                if (creator.getActiveRequestCount() > 0) {
                    creator.setActiveRequestCount(
                            creator.getActiveRequestCount() - 1);

                    userRepository.save(creator);
                }
            });
        }

        return convertToDto(requestRepository.save(request));
    }

    // CREATE DECISION ACTOR SNAPSHOT
    private ApprovalRequest.DecisionActor createActor(User user) {

        ApprovalRequest.DecisionActor actor =
                new ApprovalRequest.DecisionActor();

        actor.setUserId(user.getId());
        actor.setName(user.getName());
        actor.setRole(user.getRole().name());

        return actor;
    }

    // ADD REQUEST HISTORY
    private void addHistory(
            ApprovalRequest request,
            String action,
            RequestStatus fromStatus,
            RequestStatus toStatus,
            ApprovalRequest.DecisionActor actor,
            String remarks) {

        ApprovalRequest.HistoryEntry entry =
                new ApprovalRequest.HistoryEntry();

        entry.setAction(action);
        entry.setFromStatus(fromStatus);
        entry.setToStatus(toStatus);
        entry.setPerformedBy(actor);
        entry.setRemarks(remarks);
        entry.setAt(Instant.now());

        request.getHistory().add(entry);
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private RequestResponseDto convertToDto(
            ApprovalRequest request) {

        String creatorName = request.getCreatedBy() != null
                ? request.getCreatedBy().getName()
                : null;

        String reviewerName = request.getAssignedReviewer() != null
                ? request.getAssignedReviewer().getName()
                : null;

        return new RequestResponseDto(
                request.getId(),
                request.getRequestNo(),
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                request.getPriority(),
                request.getStatus(),
                creatorName,
                reviewerName,
                request.getSubmittedAt(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}
