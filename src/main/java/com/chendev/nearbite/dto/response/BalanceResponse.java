package com.chendev.nearbite.dto.response;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class BalanceResponse {

    private final BigDecimal balance;

    public BalanceResponse(BigDecimal balance) {
        this.balance = balance;
    }
}