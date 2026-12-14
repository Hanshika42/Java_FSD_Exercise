package com.example.approvaljwt.dto.request;

import com.example.approvaljwt.model.enums.ActorRole;


public record RequestActorDto(
        String userId,
        String name,
        ActorRole role) {
}
