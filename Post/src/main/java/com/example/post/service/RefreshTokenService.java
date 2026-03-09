package com.example.post.service;

import com.example.post.helper.exception.ResourceNotFoundException;
import com.example.post.model.RefreshToken;
import com.example.post.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;

    public void createRefreshToken(RefreshToken rf) {
        this.refreshTokenRepository.save(rf);
    }

    public RefreshToken findByToken(String token) {
        return this.refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Refresh token not found"));
    }

    public void deleteById(Long id) {
        this.refreshTokenRepository.deleteById(id);
    }

}
