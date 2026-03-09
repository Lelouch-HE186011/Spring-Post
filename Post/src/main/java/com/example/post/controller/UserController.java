/*
 * Author: Hỏi Dân IT - @hoidanit 
 *
 * This source code is developed for the course
 * "Java Spring Siêu Tốc - Tự Học Java Spring Từ Số 0 Dành Cho Beginners từ A tới Z".
 * It is intended for educational purposes only.
 * Unauthorized distribution, reproduction, or modification is strictly prohibited.
 *
 * Copyright (c) 2025 Hỏi Dân IT. All Rights Reserved.
 */

package com.example.post.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.post.helper.ApiResponse;
import com.example.post.model.User;
import com.example.post.model.dto.UserRequestDTO;
import com.example.post.model.dto.UserResponseDTO;
import com.example.post.service.UserService;

import java.awt.print.Pageable;
import java.util.List;


@RestController
@RequiredArgsConstructor
public class UserController {

	// unit test
	private final UserService userService;

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponseDTO>> createUser(@Valid @RequestBody User inputUser) {
        UserResponseDTO userInDB = this.userService.createUser(inputUser);
        return ApiResponse.created(userInDB);
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllUsers(
            @RequestParam(required = false) String role
    ) {

        List<UserResponseDTO> users = null;
        if(role != null) {
            users = this.userService.fetchUsersWithRole(role);
        } else {
            users = this.userService.fetchUsers();
        }
        return ApiResponse.success(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserById(@PathVariable Long id) {
        UserResponseDTO user = this.userService.findUserById(id);
        return ApiResponse.success(user);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<String>> updateUserById(@PathVariable Long id, @RequestBody UserRequestDTO updateUser) {
        this.userService.updateUser(id, updateUser);
        return ApiResponse.success("update user successfully");
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<String>> updateUserById(@PathVariable Long id) {
        this.userService.deleteUserById(id);
        return ApiResponse.success("delete user successfully");
    }

}
