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

import com.example.post.model.RefreshToken;
import com.example.post.model.User;
import com.example.post.model.dto.ExchangeTokenResponse;
import com.example.post.service.RefreshTokenService;
import com.example.post.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import com.example.post.config.JWTService;
import com.example.post.helper.ApiResponse;
import com.example.post.model.dto.LoginRequestDTO;
import com.example.post.model.dto.LoginResponseDTO;

@RestController
@RequiredArgsConstructor
public class AuthController {

    @Value("${minh.jwt.refresh-token-validity-in-seconds}")
    private Long refreshTokenExpiration;

    private final JWTService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

	@PostMapping("/auth/login")
	public ResponseEntity<?> postLogin(@Valid @RequestBody LoginRequestDTO dto) {
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword());

        Authentication authentication = authenticationManager.authenticate(authToken);

        User currentUser = this.userService.findUserByEmail(authentication.getName());

        String accessToken = this.jwtService.createAccessToken(authentication, currentUser.getId());
        String refreshToken = this.jwtService.createRefreshToken(currentUser);

        LoginResponseDTO res = new LoginResponseDTO();
        res.setAccessToken(accessToken);
        res.setUser(new LoginResponseDTO.UserLogin(currentUser.getId(), authentication.getName(),this.jwtService.getScope(authentication)));
        res.setRefreshToken(refreshToken);

        //set cookie refresh token
        ResponseCookie resCookies = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(true)              // bật nếu bạn dùng HTTPS
                .path("/")                 // cookie gửi mọi request
                .maxAge(refreshTokenExpiration)
                .sameSite("None")          // nếu FE/BE khác domain → cần "None"
                .build();

        ApiResponse<LoginResponseDTO> finalData = new ApiResponse<>(
                HttpStatus.OK,"",res, "");

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, resCookies.toString()).body(finalData);
	}

    @PostMapping("/auth/refresh")
    public ResponseEntity<?> refreshToken(@RequestParam("token") String refreshToken) {
        ExchangeTokenResponse res = this.jwtService.handleExchangeToken(refreshToken);
        return ApiResponse.success(res);
    }

    @PostMapping("/auth/refresh-with-cookie")
    public ResponseEntity<?> refreshTokenWithCookie(@CookieValue(required = false) String refreshToken) {
        ExchangeTokenResponse res = this.jwtService.handleExchangeToken(refreshToken);

        //set cookie refresh token
        ResponseCookie resCookies = ResponseCookie.from("refresh_token", res.getRefreshToken())
                .httpOnly(true)
                .secure(true)              // bật nếu bạn dùng HTTPS
                .path("/")                 // cookie gửi mọi request
                .maxAge(refreshTokenExpiration)
                .sameSite("None")          // nếu FE/BE khác domain → cần "None"
                .build();

        ApiResponse<ExchangeTokenResponse> finalData = new ApiResponse<>(
                HttpStatus.OK,"",res, "");

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, resCookies.toString()).body(finalData);

    }

    @GetMapping("/auth/account")
    public ResponseEntity<?> getAccount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) auth.getPrincipal();

        String userId = jwt.getClaimAsString("id");
        String username = jwt.getSubject();
        String role = jwt.getClaimAsString("scope");

        LoginResponseDTO.UserLogin user = new LoginResponseDTO.UserLogin();
        user.setId(Long.parseLong(userId));
        user.setUsername(username);
        user.setRole(role);

        return ApiResponse.success(user);
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<?> logout(@AuthenticationPrincipal Jwt jwt,
                                    @CookieValue(required = false) String refreshToken) {
        String userId = jwt.getClaimAsString("id");
        String username = jwt.getSubject();

        RefreshToken currentTokenInDB = this.refreshTokenService.findByToken(refreshToken);
        this.refreshTokenService.deleteById(currentTokenInDB.getId());

        ResponseCookie deleteSpringCookie = ResponseCookie
                .from("refreshToken", null)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(0)
                .build();

        ApiResponse<String> finalData = new ApiResponse<>(
                HttpStatus.OK,"","ok", "");

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, deleteSpringCookie.toString()).body(finalData);
    }
}
