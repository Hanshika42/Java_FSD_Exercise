package com.training.employeemanagement.controller;

import com.training.employeemanagement.common.ApiResponse;
import com.training.employeemanagement.dto.RegisterEmployeeRequest;
import com.training.employeemanagement.dto.UpdateEmployeeRequest;
import com.training.employeemanagement.dto.EmployeeResponse;
import com.training.employeemanagement.service.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Operation(summary = "Add a new employee")
    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> addEmployee(
            @Valid @RequestBody RegisterEmployeeRequest request) {

        EmployeeResponse employee = employeeService.addEmployee(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Employee added successfully", employee));
    }

    @Operation(summary = "Get all employees")
    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getAllEmployees() {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Employees retrieved successfully",
                        employeeService.getAllEmployees()));
    }

    @Operation(summary = "Get an employee by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Employee retrieved successfully",
                        employeeService.getEmployeeById(id)));
    }

    @Operation(summary = "Update employee details")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateEmployeeRequest request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Employee updated successfully",
                        employeeService.updateEmployee(id, request)));
    }

    @Operation(summary = "Delete an employee")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(
            @PathVariable Integer id) {

        employeeService.deleteEmployee(id);

        return ResponseEntity.ok(
                ApiResponse.success("Employee deleted successfully", null));
    }
}
