package com.example.approvaljwt.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.approvaljwt.model.ApprovalRequest;

public interface RequestRepository extends MongoRepository<ApprovalRequest, String> {

    Optional<ApprovalRequest> findByRequestNo(String requestNo);

    boolean existsByRequestNo(String requestNo);

    List<ApprovalRequest> findByDeletedFalseOrderByCreatedAtDesc();

   
    List<ApprovalRequest> findByCreatedByUserIdAndDeletedFalseOrderByCreatedAtDesc(String userId);
}
