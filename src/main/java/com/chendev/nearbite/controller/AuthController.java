package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.request.LoginRequest;
import com.chendev.nearbite.dto.request.RegisterRequest;
import com.chendev.nearbite.dto.response.LoginResponse;
import com.chendev.nearbite.dto.response.RegisterResponse;
import com.chendev.nearbite.security.JwtTokenProvider;
import com.chendev.nearbite.service.UserService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtTokenProvider tokenProvider;
    private final RedisTemplate<String, String> redisTemplate;

    public AuthController(UserService userService, JwtTokenProvider tokenProvider,
                          RedisTemplate<String, String> redisTemplate) {
        this.userService = userService;
        this.tokenProvider = tokenProvider;
        this.redisTemplate = redisTemplate;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(userService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            try {
                // blacklist for remaining token lifetime, key auto-expires, no cleanup needed
                Date expiration = tokenProvider.getExpiration(token);
                long ttl = expiration.getTime() - System.currentTimeMillis();
                if (ttl > 0) {
                    redisTemplate.opsForValue().set("blacklist:" + token, "1", ttl, TimeUnit.MILLISECONDS);
                }
            } catch (Exception e) {
                // invalid or expired token(nothing to blacklist)
            }
        }
        return ResponseEntity.noContent().build();
    }
}