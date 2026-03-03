package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.PageResult;
import com.example.demo.common.Result;
import com.example.demo.dto.TransactionStatisticsResponse;
import com.example.demo.entity.Transaction;
import com.example.demo.service.TransactionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @GetMapping
    public Result<PageResult<Transaction>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest httpRequest) {
        
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        Page<Transaction> pageParam = new Page<>(page, size);
        IPage<Transaction> result = transactionService.getPage(pageParam, accountId, type, startDate, endDate);
        
        PageResult<Transaction> pageResult = PageResult.of(
            result.getTotal(), page, size, result.getRecords());
        
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<Transaction> getById(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        Transaction transaction = transactionService.getById(id);
        if (transaction == null) {
            return Result.error(404, "交易记录不存在");
        }
        return Result.success(transaction);
    }

    @GetMapping("/statistics")
    public Result<TransactionStatisticsResponse> statistics(
            @RequestParam Long accountId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest httpRequest) {
        
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        TransactionStatisticsResponse stats = transactionService.getStatistics(accountId, startDate, endDate);
        return Result.success(stats);
    }
}