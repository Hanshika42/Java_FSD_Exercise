
package com.training.approvalworkflow.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.training.approvalworkflow.common.exception.ResourceNotFoundException;
import com.training.approvalworkflow.dto.UserResponseDto;
import com.training.approvalworkflow.model.User;
import com.training.approvalworkflow.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get all users
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // Get user by ID
    public UserResponseDto getUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        ));

        return convertToDto(user);
    }

    // Get user entity by ID for internal service operations
    public User findUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        ));
    }

    // Activate or deactivate a user
    public UserResponseDto updateUserStatus(String id, boolean active) {
        User user = findUserById(id);

        user.setActive(active);

        return convertToDto(userRepository.save(user));
    }

    // Convert User entity into safe response DTO
    private UserResponseDto convertToDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getActiveRequestCount()
        );
    }
}
