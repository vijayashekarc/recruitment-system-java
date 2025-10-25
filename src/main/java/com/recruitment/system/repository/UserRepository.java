package com.recruitment.system.repository;

import com.recruitment.system.model.User;
import com.recruitment.system.model.UserType;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    List<User> findByUserType(UserType userType);
}