
package com.training.employeeregisteration.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.training.employeeregisteration.common.exception.DuplicateEmailException;
import com.training.employeeregisteration.common.exception.ResourceNotFoundException;
import com.training.employeeregisteration.dto.EmployeeResponse;
import com.training.employeeregisteration.dto.RegisterEmployeeRequest;
import com.training.employeeregisteration.dto.UpdateEmployeeRequest;
import com.training.employeeregisteration.model.Employee;
import com.training.employeeregisteration.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeResponse addEmployee(RegisterEmployeeRequest request) {
        String email = normalizeEmail(request.getEmail());

        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(
                    "An employee with this email already exists");
        }

        Employee employee = new Employee(
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
                request.getMobileNumber(),
                request.getDepartment(),
                request.getDesignation(),
                request.getSalary()
        );

        return toResponse(employeeRepository.save(employee));
    }

    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public EmployeeResponse getEmployeeById(String id) {
        return toResponse(findEmployee(id));
    }

    public EmployeeResponse updateEmployee(
            String id, UpdateEmployeeRequest request) {

        Employee employee = findEmployee(id);
        String email = normalizeEmail(request.getEmail());

        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(
                email, id)) {
            throw new DuplicateEmailException(
                    "That email is already used by another employee");
        }

        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(email);
        employee.setMobileNumber(request.getMobileNumber());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setSalary(request.getSalary());

        return toResponse(employeeRepository.save(employee));
    }

    public void deleteEmployee(String id) {
        Employee employee = findEmployee(id);
        employeeRepository.delete(employee);
    }

    private Employee findEmployee(String id) {
        return employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getMobileNumber(),
                employee.getDepartment(),
                employee.getDesignation(),
                employee.getSalary()
        );
    }
}
