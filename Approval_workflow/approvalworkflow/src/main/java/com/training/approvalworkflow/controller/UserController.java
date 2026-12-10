
package com.training.approvalworkflow.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.training.approvalworkflow.common.ApiResponse;
import com.training.approvalworkflow.dto.UserResponseDto;
import com.training.approvalworkflow.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get all users
    @GetMapping
    public ApiResponse<List<UserResponseDto>> getAllUsers() {

        return new ApiResponse<>(
                true,
                "Users retrieved successfully",
                userService.getAllUsers(),
                Instant.now()
        );
    }

    // Get user by ID
    @GetMapping("/{id}")
    public ApiResponse<UserResponseDto> getUserById(
            @PathVariable String id) {

        return new ApiResponse<>(
                true,
                "User retrieved successfully",
                userService.getUserById(id),
                Instant.now()
        );
    }

    // Update user active status
    @PatchMapping("/{id}/status")
    public ApiResponse<UserResponseDto> updateUserStatus(
            @PathVariable String id,
            @RequestParam boolean active) {

        return new ApiResponse<>(
                true,
                "User status updated successfully",
                userService.updateUserStatus(id, active),
                Instant.now()
        );
    }
}
