
package com.training.approvalworkflow.dto;

import jakarta.validation.constraints.NotBlank;

public record RequestDecisionDto(

    @NotBlank
    String reviewerUserId,

    String reason

) {
}
