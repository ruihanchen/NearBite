package com.chendev.nearbite.dto.response;

import lombok.Getter;

@Getter
public class RegisterResponse {

    private final Long userId;
    private final String email;
    private final String role;

    public RegisterResponse(Long userId, String email, String role) {
        this.userId = userId;
        this.email = email;
        this.role = role;
    }
}