package com.example.approvaljwt.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import com.example.approvaljwt.model.enums.ActorRole;
import com.example.approvaljwt.model.enums.DecisionOutcome;
import com.example.approvaljwt.model.enums.HistoryAction;
import com.example.approvaljwt.model.enums.RequestCategory;
import com.example.approvaljwt.model.enums.RequestPriority;
import com.example.approvaljwt.model.enums.RequestStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@Document(collection = "requests")
public class ApprovalRequest {

    @Id
    private String id;

    @Indexed(unique = true)
    private String requestNo;

    private String title;
    private String description;
    private RequestCategory category;
    private RequestPriority priority;
    private RequestStatus status;

    private UserSnapshot createdBy;
    private UserSnapshot assignedReviewer;
    private Instant submittedAt;
    private SlaInfo sla;
    private Instant escalatedAt;
    private Decision decision;
    private Instant closedAt;

    private Boolean archived = false;
    private Instant archivedAt;
    private Boolean deleted = false;
    private Instant deletedAt;

    private List<HistoryEntry> history = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
    private Long version = 0L;

    
    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    public static class UserSnapshot {
        // Stored as ObjectId (same as the sample data), exposed as String in Java.
        @Field(targetType = FieldType.OBJECT_ID)
        private String userId;
        private String name;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SlaInfo {
        private Instant dueAt;
        private Boolean breached = false;
        private Instant breachedAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Decision {
        private DecisionOutcome outcome;
        private DecisionActor by;
        private String reason;
        private Instant at;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DecisionActor {
        @Field(targetType = FieldType.OBJECT_ID)
        private String userId;
        private String name;
        private ActorRole role;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HistoryEntry {
        private HistoryAction action;
        private RequestStatus fromStatus;
        private RequestStatus toStatus;
        private DecisionActor performedBy;
        private String remarks;
        private Instant at;
    }
}
