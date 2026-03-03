package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoginRequest {
    private String username;
    private String password;
}