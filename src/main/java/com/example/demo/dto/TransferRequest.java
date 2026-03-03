package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {
    private Long fromAccountId;
    private String toAccountNo;
    private String toAccountName;
    private String toBankName;
    private BigDecimal amount;
    private String purpose;
    private String remark;
}