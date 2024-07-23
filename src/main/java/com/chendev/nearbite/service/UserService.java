package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.SignupRequest;
import com.chendev.nearbite.entity.User;

import java.math.BigDecimal;
import java.util.Set;

public interface UserService {

    User register(SignupRequest request);

    User login(String email, String password);

    BigDecimal getBalance(Long userId);

    BigDecimal topUp(Long userId, BigDecimal amount);

    Set<Long> getFavoriteIds(Long userId);

    boolean toggleFavorite(Long userId, Long restaurantId);
}