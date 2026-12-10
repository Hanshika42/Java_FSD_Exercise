package com.training.approvalworkflow.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.training.approvalworkflow.enums.RequestStatus;
import com.training.approvalworkflow.model.ApprovalRequest;

public interface RequestRepository extends MongoRepository<ApprovalRequest, String> {

    Optional<ApprovalRequest> findByRequestNo(String requestNo);

    List<ApprovalRequest> findByCreatedByUserIdAndDeletedFalse(String userId);

    List<ApprovalRequest> findByAssignedReviewerUserIdAndStatusAndDeletedFalse(
            String reviewerId, RequestStatus status);

    boolean existsByRequestNo(String requestNo);
}