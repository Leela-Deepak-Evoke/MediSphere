package com.deepak.MediSphere.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.deepak.MediSphere.dto.UserDTO;
import com.deepak.MediSphere.model.User;
import com.deepak.MediSphere.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ✅ CREATE USER
    @PostMapping("/user")
    public ResponseEntity<User> createUser(@RequestBody UserDTO userDTO,
            @RequestParam String role) {

        User user = userService.createUser(userDTO, role);

        return ResponseEntity.ok(user);
    }

    // ✅ GET ALL USERS
    @GetMapping("/allusers")
    public ResponseEntity<List<User>> getAllUsers() {

        List<User> users = userService.getAllUsers();

        return ResponseEntity.ok(users);
    }

    // ✅ GET USER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {

        User user = userService.getUserById(id);

        return ResponseEntity.ok(user);
    }

    // ✅ UPDATE USER
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable String id,
            @RequestBody UserDTO userDTO) {

        User updatedUser = userService.updateUser(id, userDTO);

        return ResponseEntity.ok(updatedUser);
    }

    // ✅ DELETE USER (SOFT DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id) {

        userService.deleteUser(id);

        return ResponseEntity.ok("User deactivated successfully");
    }
}