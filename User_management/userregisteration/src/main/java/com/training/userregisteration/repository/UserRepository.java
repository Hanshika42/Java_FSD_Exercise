package com.training.userregisteration.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.training.userregisteration.model.User;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String > {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, String id);
    //Optional<User> findByEmailIgnoreCase(String email);
}
