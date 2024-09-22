package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.request.LoginRequest;
import com.chendev.nearbite.dto.request.RegisterRequest;
import com.chendev.nearbite.dto.response.LoginResponse;
import com.chendev.nearbite.dto.response.BalanceResponse;
import com.chendev.nearbite.dto.response.RegisterResponse;
import com.chendev.nearbite.dto.response.RestaurantResponse;
import com.chendev.nearbite.exception.BadRequestException;
import com.chendev.nearbite.exception.ResourceNotFoundException;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import com.chendev.nearbite.security.JwtTokenProvider;
import com.chendev.nearbite.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private static final BigDecimal WELCOME_BONUS = new BigDecimal("100.00");
    private static final BigDecimal MAX_BALANCE = new BigDecimal("1000.00");

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public UserService(UserRepository userRepository, RestaurantRepository restaurantRepository,
                       PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        // no existsByEmail check, DB unique constraint catches duplicates,
        // DIV handler returns generic 409 (prevents user enumeration)
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName() != null ? request.getFirstName().trim() : null);
        user.setLastName(request.getLastName() != null ? request.getLastName().trim() : null);
        user.setRole(request.getRole());
        user.setBalance(WELCOME_BONUS);
        User saved = userRepository.save(user);

        log.info("User registered: userId={}, email={}", saved.getId(), email);
        return new RegisterResponse(saved.getId(), saved.getEmail(), saved.getRole().name());
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String token = tokenProvider.generateToken(authentication);
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        log.info("Login: userId={}", principal.getId());
        return new LoginResponse(token, principal.getId(), principal.getUsername(), principal.getRole());
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalance(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return new BalanceResponse(user.getBalance());
    }

    @Transactional
    public BalanceResponse topUp(Long userId, BigDecimal amount) {
        // @Valid on controller handles @Positive and @DecimalMax("200.00")
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        BigDecimal newBalance = user.getBalance().add(amount);
        if (newBalance.compareTo(MAX_BALANCE) > 0) {
            throw new BadRequestException("Balance cannot exceed $" + MAX_BALANCE);
        }

        user.setBalance(newBalance);
        userRepository.save(user);

        log.info("Top-up: userId={}, amount={}, newBalance={}", userId, amount, newBalance);
        return new BalanceResponse(newBalance);
    }

    @Transactional(readOnly = true)
    public Set<Long> getFavoriteIds(Long userId) {
        return userRepository.findFavoriteRestaurantIds(userId);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getFavoriteRestaurants(Long userId) {
        Set<Long> favoriteIds = userRepository.findFavoriteRestaurantIds(userId);
        if (favoriteIds.isEmpty()) {
            return List.of();
        }
        return restaurantRepository.findAllById(favoriteIds).stream()
                .map(RestaurantResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(Long userId, Long restaurantId) {
        return userRepository.isFavorite(userId, restaurantId);
    }

    @Transactional
    public boolean toggleFavorite(Long userId, Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found");
        }

        boolean alreadyFavorited = userRepository.isFavorite(userId, restaurantId);
        if (alreadyFavorited) {
            userRepository.removeFavorite(userId, restaurantId);
        } else {
            userRepository.addFavorite(userId, restaurantId);
        }
        return !alreadyFavorited;
    }
}