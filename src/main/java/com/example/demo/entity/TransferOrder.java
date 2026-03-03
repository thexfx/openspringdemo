package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("transfer_orders")
public class TransferOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long fromAccountId;
    private String fromAccountNo;
    private String toAccountNo;
    private String toAccountName;
    private String toBankName;
    private BigDecimal amount;
    private String purpose;
    private Integer status;
    private Long applicantId;
    private Long approverId;
    private LocalDateTime approveTime;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}