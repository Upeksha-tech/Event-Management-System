package com.example.CRUD_application.repository;

import com.example.CRUD_application.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User,Long> {
   Optional<User> findByEmail(String email);
   List<User> findByNameContainingIgnoreCase(String name);
}
