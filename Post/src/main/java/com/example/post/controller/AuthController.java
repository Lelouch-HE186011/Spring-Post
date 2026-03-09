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
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.example.post.config.JWTService;
import com.example.post.helper.ApiResponse;
import com.example.post.model.dto.LoginRequestDTO;
import com.example.post.model.dto.LoginResponseDTO;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final JWTService jwtService;
    private final AuthenticationManager authenticationManager;

	@PostMapping("/auth/login")
	public ResponseEntity<?> postLogin(@Valid @RequestBody LoginRequestDTO dto) {
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword());

        Authentication authentication = authenticationManager.authenticate(authToken);

        String accessToken = this.jwtService.createAccessToken(authentication);

        LoginResponseDTO res = new LoginResponseDTO();
        res.setAccessToken(accessToken);
        res.setUser(new LoginResponseDTO.UserLogin(authentication.getName(),this.jwtService.getScope(authentication)));

        return ApiResponse.success(res);
	}

}
