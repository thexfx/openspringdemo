package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.dto.TransactionStatisticsResponse;
import com.example.demo.entity.Transaction;
import com.example.demo.mapper.TransactionMapper;
import com.example.demo.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class TransactionServiceImpl extends ServiceImpl<TransactionMapper, Transaction> implements TransactionService {

    @Autowired
    private TransactionMapper transactionMapper;

    @Override
    public IPage<Transaction> getPage(Page<Transaction> page, Long accountId, String type, String startDate, String endDate) {
        LambdaQueryWrapper<Transaction> wrapper = new LambdaQueryWrapper<>();
        
        if (accountId != null) {
            wrapper.eq(Transaction::getAccountId, accountId);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Transaction::getTransactionType, type);
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(Transaction::getCreatedAt, LocalDate.parse(startDate).atStartOfDay());
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(Transaction::getCreatedAt, LocalDate.parse(endDate).plusDays(1).atStartOfDay());
        }
        
        wrapper.orderByDesc(Transaction::getCreatedAt);
        return this.page(page, wrapper);
    }

    @Override
    public TransactionStatisticsResponse getStatistics(Long accountId, String startDate, String endDate) {
        LocalDateTime start = startDate != null && !startDate.isEmpty() 
            ? LocalDate.parse(startDate).atStartOfDay() 
            : LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = endDate != null && !endDate.isEmpty() 
            ? LocalDate.parse(endDate).plusDays(1).atStartOfDay() 
            : LocalDate.now().plusDays(1).atStartOfDay();
        
        TransactionStatisticsResponse response = new TransactionStatisticsResponse();
        response.setAccountId(accountId);
        response.setStartDate(start.format(DateTimeFormatter.ISO_LOCAL_DATE));
        response.setEndDate(end.minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE));
        
        BigDecimal totalIn = transactionMapper.sumAmountByTypeAndTime(accountId, "TRANSFER_IN", start, end);
        BigDecimal totalOut = transactionMapper.sumAmountByTypeAndTime(accountId, "TRANSFER_OUT", start, end);
        
        response.setTotalInAmount(totalIn != null ? totalIn : BigDecimal.ZERO);
        response.setTotalOutAmount(totalOut != null ? totalOut : BigDecimal.ZERO);
        response.setNetAmount(response.getTotalInAmount().subtract(response.getTotalOutAmount()));
        
        LambdaQueryWrapper<Transaction> inWrapper = new LambdaQueryWrapper<>();
        inWrapper.eq(Transaction::getAccountId, accountId)
                 .eq(Transaction::getTransactionType, "TRANSFER_IN")
                 .eq(Transaction::getStatus, 1)
                 .between(Transaction::getCreatedAt, start, end);
        response.setTotalInCount((int) this.count(inWrapper));
        
        LambdaQueryWrapper<Transaction> outWrapper = new LambdaQueryWrapper<>();
        outWrapper.eq(Transaction::getAccountId, accountId)
                  .eq(Transaction::getTransactionType, "TRANSFER_OUT")
                  .eq(Transaction::getStatus, 1)
                  .between(Transaction::getCreatedAt, start, end);
        response.setTotalOutCount((int) this.count(outWrapper));
        
        List<TransactionStatisticsResponse.TypeStatistics> byType = new ArrayList<>();
        
        String[] types = {"TRANSFER_IN", "TRANSFER_OUT", "DEPOSIT", "WITHDRAW"};
        for (String type : types) {
            BigDecimal amount = transactionMapper.sumAmountByTypeAndTime(accountId, type, start, end);
            LambdaQueryWrapper<Transaction> countWrapper = new LambdaQueryWrapper<>();
            countWrapper.eq(Transaction::getAccountId, accountId)
                       .eq(Transaction::getTransactionType, type)
                       .eq(Transaction::getStatus, 1)
                       .between(Transaction::getCreatedAt, start, end);
            int count = (int) this.count(countWrapper);
            
            TransactionStatisticsResponse.TypeStatistics stats = new TransactionStatisticsResponse.TypeStatistics();
            stats.setType(type);
            stats.setCount(count);
            stats.setAmount(amount != null ? amount : BigDecimal.ZERO);
            byType.add(stats);
        }
        response.setByType(byType);
        
        return response;
    }
}