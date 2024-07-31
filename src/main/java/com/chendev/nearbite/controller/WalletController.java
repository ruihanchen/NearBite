package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.request.TopUpRequest;
import com.chendev.nearbite.dto.response.BalanceResponse;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final UserService userService;

    public WalletController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(userService.getBalance(currentUser.getId()));
    }

    @PostMapping("/topup")
    public ResponseEntity<BalanceResponse> topUp(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @Valid @RequestBody TopUpRequest request) {
        return ResponseEntity.ok(userService.topUp(currentUser.getId(), request.getAmount()));
    }
}