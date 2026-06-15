package com.example.CRUD_application.service;

import com.example.CRUD_application.model.User;
import java.util.List;

public interface UserService {
    User registerUser(User user);
    User loginUser(String email, String password);
    List<User> getAllUsers();
    User getUserById(Long id);
    User updateProfile(User user, Long id);
    User updateUserRole(Long id, String role);
    void deleteAccount(Long id);
    List<User> searchUsersByName(String name);
}
