package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.dto.TransactionStatisticsResponse;
import com.example.demo.entity.Transaction;

public interface TransactionService extends IService<Transaction> {
    IPage<Transaction> getPage(Page<Transaction> page, Long accountId, String type, String startDate, String endDate);
    TransactionStatisticsResponse getStatistics(Long accountId, String startDate, String endDate);
}