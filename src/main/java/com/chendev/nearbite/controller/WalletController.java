package com.chendev.nearbite.controller;

import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final UserService userService;

    public WalletController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/balance")
    public ResponseEntity<Map<String, Object>> getBalance(@AuthenticationPrincipal UserPrincipal currentUser) {
        BigDecimal balance = userService.getBalance(currentUser.getId());
        Map<String, Object> response = new HashMap<>();
        response.put("balance", balance);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/topup")
    public ResponseEntity<Map<String, Object>> topUp(@AuthenticationPrincipal UserPrincipal currentUser,
                                                     @RequestParam BigDecimal amount) {
        BigDecimal newBalance = userService.topUp(currentUser.getId(), amount);
        Map<String, Object> response = new HashMap<>();
        response.put("balance", newBalance);
        response.put("message", "Top-up successful");
        return ResponseEntity.ok(response);
    }
}