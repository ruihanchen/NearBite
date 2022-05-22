package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.SignupRequest;
import com.chendev.nearbite.model.User;

public interface UserService {

    User register(SignupRequest request);

    User login(String email, String password);
}