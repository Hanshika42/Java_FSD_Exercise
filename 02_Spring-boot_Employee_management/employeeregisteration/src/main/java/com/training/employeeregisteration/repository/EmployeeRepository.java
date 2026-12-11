package com.training.employeeregisteration.repository;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.training.employeeregisteration.model.Employee;

public interface EmployeeRepository extends MongoRepository<Employee, String> {

    Optional<Employee> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, String id);
}
