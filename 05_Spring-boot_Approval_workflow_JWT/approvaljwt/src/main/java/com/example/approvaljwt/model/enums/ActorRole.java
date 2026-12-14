package com.example.approvaljwt.model.enums;


public enum ActorRole {
    ADMIN,
    REVIEWER,
    USER,
    SYSTEM;

    
    public static ActorRole from(Role role) {
        return ActorRole.valueOf(role.name());
    }
}
