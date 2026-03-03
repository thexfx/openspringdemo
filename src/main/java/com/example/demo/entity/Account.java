package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("accounts")
public class Account {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String accountNo;
    private String accountName;
    private String companyName;
    private BigDecimal balance;
    private BigDecimal frozenAmount;
    private String currency;
    private String accountType;
    private Integer status;
    private BigDecimal dailyLimit;
    private BigDecimal singleLimit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}