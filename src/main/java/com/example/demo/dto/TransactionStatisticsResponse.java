package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class TransactionStatisticsResponse {
    private Long accountId;
    private String startDate;
    private String endDate;
    private BigDecimal totalInAmount;
    private Integer totalInCount;
    private BigDecimal totalOutAmount;
    private Integer totalOutCount;
    private BigDecimal netAmount;
    private List<TypeStatistics> byType;

    @Data
    public static class TypeStatistics {
        private String type;
        private Integer count;
        private BigDecimal amount;
    }
}