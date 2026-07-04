package com.demo.aopadvice.controller;

import com.demo.aopadvice.dto.ApiResponse;
import com.demo.aopadvice.dto.UserDto;
import com.demo.aopadvice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserDto>> createUser(@Valid @RequestBody UserDto userDto) {
        UserDto createdUser = userService.createUser(userDto);
        return new ResponseEntity<>(
                ApiResponse.success(createdUser, "User created successfully"), 
                HttpStatus.CREATED
        );
    }

    @GetMapping("/{id}/slow")
    public ResponseEntity<ApiResponse<UserDto>> getSlowUser(@PathVariable Long id) {
        UserDto user = userService.getSlowUserInfo(id);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully (slow endpoint)"));
    }
}
