package com.example.CRUD_application.service.impl;

import com.example.CRUD_application.model.User;
import com.example.CRUD_application.repository.UserRepository;
import com.example.CRUD_application.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository repo;

    @Override
    public User registerUser(User user){
        if(repo.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use");
        }
        user.setRole("USER"); // Default role
        return repo.save(user);
    }

    @Override
    public User loginUser(String email, String password) {
        User user = repo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        if(!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid credentials");
        }
        return user;
    }

    @Override
    public List<User> getAllUsers() {
        return repo.findAll();
    }

    @Override
    public User getUserById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User updateProfile(User user, Long id) {
        User existingUser = repo.findById(id).orElseThrow(
                ()-> new RuntimeException("User not found")
        );
        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existingUser.setPassword(user.getPassword());
        }
        existingUser.setPhone(user.getPhone());
        return repo.save(existingUser);
    }

    @Override
    public User updateUserRole(Long id, String role) {
        User existingUser = repo.findById(id).orElseThrow(
                ()-> new RuntimeException("User not found")
        );
        existingUser.setRole(role);
        return repo.save(existingUser);
    }

    @Override
    public void deleteAccount(Long id) {
        repo.findById(id).orElseThrow(()-> new RuntimeException("User not found"));
        repo.deleteById(id);
    }

    @Override
    public List<User> searchUsersByName(String name) {
        return repo.findByNameContainingIgnoreCase(name);
    }
}
