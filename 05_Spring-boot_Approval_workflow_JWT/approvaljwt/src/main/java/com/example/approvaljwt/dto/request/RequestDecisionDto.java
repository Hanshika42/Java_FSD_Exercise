package com.example.approvaljwt.dto.request;

import jakarta.validation.constraints.Size;


public record RequestDecisionDto(@Size(max = 1000) String reason) {
}
