package com.chendev.nearbite.dto.response;

import lombok.Getter;

@Getter
public class LoginResponse {

    private final String token;
    private final String tokenType = "Bearer";
    private final Long userId;
    private final String email;
    private final String role;

    public LoginResponse(String token, Long userId, String email, String role) {
        this.token = token;
        this.userId = userId;
        this.email = email;
        this.role = role;
    }
}