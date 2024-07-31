package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.request.RegisterRequest;
import com.chendev.nearbite.dto.response.BalanceResponse;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.UserRole;
import com.chendev.nearbite.exception.BadRequestException;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import com.chendev.nearbite.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RestaurantRepository restaurantRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider tokenProvider;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(
                userRepository, restaurantRepository, passwordEncoder,
                authenticationManager, tokenProvider);
    }

    //register

    @Test
    void registerShouldCreateUserWithWelcomeBonusAndNormalizedEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("  Test@Gmail.COM  ");
        request.setPassword("password123");
        request.setFirstName("Test");
        request.setLastName("User");
        request.setRole(UserRole.CUSTOMER);

        when(passwordEncoder.encode("password123")).thenReturn("encoded-hash");
        when(userRepository.save(any())).thenAnswer(i -> {
            User user = i.getArgument(0);
            user.setId(1L);
            return user;
        });

        userService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(saved.getEmail()).isEqualTo("test@gmail.com");
        assertThat(saved.getBalance()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(saved.getPassword()).isEqualTo("encoded-hash");
        assertThat(saved.getRole()).isEqualTo(UserRole.CUSTOMER);
    }

    //topUp

    @Test
    void topUpShouldAddToBalance() {
        User user = buildUser(1L, new BigDecimal("500.00"));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        BalanceResponse response = userService.topUp(1L, new BigDecimal("150.00"));

        assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("650.00"));
        assertThat(user.getBalance()).isEqualByComparingTo(new BigDecimal("650.00"));
    }

    // @Positive and @DecimalMax("200.00") on TopUpRequest handle amount bounds at controller layer

    @Test
    void topUpShouldRejectIfBalanceWouldExceedMax() {
        User user = buildUser(1L, new BigDecimal("900.00"));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.topUp(1L, new BigDecimal("150.00")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("cannot exceed");
    }

    //helpers

    private User buildUser(Long id, BigDecimal balance) {
        User user = new User();
        user.setId(id);
        user.setBalance(balance);
        user.setRole(UserRole.CUSTOMER);
        return user;
    }
}