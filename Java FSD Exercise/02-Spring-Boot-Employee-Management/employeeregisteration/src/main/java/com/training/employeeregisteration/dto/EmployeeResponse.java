package com.training.employeemanagement.dto;

public record EmployeeResponse(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String mobileNumber,
        String department,
        String designation,
        Double salary
) {
}

