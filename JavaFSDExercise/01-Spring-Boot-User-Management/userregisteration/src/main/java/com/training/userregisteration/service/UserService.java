package com.training.userregisteration.service;

import com.training.userregisteration.dto.RegisterRequest;
import com.training.userregisteration.dto.UpdateUserRequest;
import com.training.userregisteration.dto.UserResponse;
import com.training.userregisteration.common.exception.DuplicateEmailException;
import com.training.userregisteration.common.exception.ResourceNotFoundException;
import com.training.userregisteration.model.User;
import com.training.userregisteration.model.Status;
import com.training.userregisteration.repository.UserRepository;


import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

//import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    // Temporary in-memory storage. Data is lost when the application stops.
   // private final List<User> users = new ArrayList<>();

    private final PasswordEncoder passwordEncoder;
//private int nextId = 1;

    private final UserRepository userRepository;

    public UserService(PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());

       // boolean emailExists = users.stream()
               // .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));

       // if (emailExists) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        User user = new User(
                //nextId++,
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
                passwordEncoder.encode(request.getPassword()),
                request.getMobileNumber(),
                Status.ACTIVE
        );

        //users.add(user);
        return toResponse(userRepository.save(user));
    }

    public List<UserResponse> getAllUsers() {
//return users.stream()
                //.map(this::toResponse)
                //.toList();
        return userRepository.findAll().stream()
                                .map(this::toResponse)
                                .toList();
    }

    public UserResponse getUserById(String id) {
       return toResponse(findUser(id));
      // return toResponse(userRepository.findById(id));
    }

    public UserResponse updateUser(String id, UpdateUserRequest request) {
        User user = findUser(id);
        String email = normalizeEmail(request.getEmail());

//boolean emailUsedByAnotherUser = users.stream()
             //   .anyMatch(existing -> existing.getEmail().equalsIgnoreCase(email)
               //         && !existing.getId().equals(id));

     //   if (emailUsedByAnotherUser) {
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateEmailException("That email is already used by another user");
        }

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(email);
        user.setMobileNumber(request.getMobileNumber());
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        //return toResponse(user);
        return toResponse(userRepository.save(user));
    }

    public void deleteUser(String id) {
        User user = findUser(id);
        userRepository.delete(user);
        //users.remove(user);
    }

    private User findUser(String id) {
       // return users.stream()
               // .filter(user -> user.getId().equals(id))
              //  .findFirst()
              //  .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return userRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("resource not found by id " +id ));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponse toResponse(User user) {
        // Password is intentionally excluded from all API responses.
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getStatus()
        );
    }
}

