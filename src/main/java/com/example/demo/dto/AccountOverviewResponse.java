package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountOverviewResponse {
    private Long accountId;
    private String accountNo;
    private String accountName;
    private BigDecimal balance;
    private BigDecimal frozenAmount;
    private BigDecimal availableBalance;
    private BigDecimal todayInAmount;
    private BigDecimal todayOutAmount;
    private BigDecimal monthInAmount;
    private BigDecimal monthOutAmount;
}