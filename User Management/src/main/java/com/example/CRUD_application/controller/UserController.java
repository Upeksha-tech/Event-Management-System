package com.example.CRUD_application.controller;

import com.example.CRUD_application.model.User;
import com.example.CRUD_application.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService service;

    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@RequestBody User user){
        return new ResponseEntity<>(service.registerUser(user), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<User> loginUser(@RequestBody Map<String, String> credentials){
        String email = credentials.get("email");
        String password = credentials.get("password");
        return new ResponseEntity<>(service.loginUser(email, password), HttpStatus.OK);
    }

    @GetMapping
    public List<User> getAllUsers(){
        return service.getAllUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable("id") Long id){
        return new ResponseEntity<>(service.getUserById(id), HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<User>> searchUsers(@RequestParam("name") String name){
        return new ResponseEntity<>(service.searchUsersByName(name), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateProfile(@PathVariable("id") Long id, @RequestBody User user){
        return new ResponseEntity<>(service.updateProfile(user, id), HttpStatus.OK);
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<User> updateUserRole(@PathVariable("id") Long id, @RequestBody Map<String, String> payload){
        return new ResponseEntity<>(service.updateUserRole(id, payload.get("role")), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAccount(@PathVariable("id") Long id){
        service.deleteAccount(id);
        return new ResponseEntity<>("User account deleted successfully.", HttpStatus.OK);
    }
}
