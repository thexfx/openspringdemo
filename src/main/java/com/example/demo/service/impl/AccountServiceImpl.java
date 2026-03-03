package com.example.demo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.dto.AccountOverviewResponse;
import com.example.demo.entity.Account;
import com.example.demo.mapper.AccountMapper;
import com.example.demo.mapper.TransactionMapper;
import com.example.demo.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {

    @Autowired
    private TransactionMapper transactionMapper;

    @Override
    public List<Account> getAccountsByUserId(Long userId) {
        return this.list();
    }

    @Override
    public AccountOverviewResponse getAccountOverview(Long accountId) {
        Account account = this.getById(accountId);
        if (account == null) {
            return null;
        }
        
        AccountOverviewResponse response = new AccountOverviewResponse();
        response.setAccountId(account.getId());
        response.setAccountNo(account.getAccountNo());
        response.setAccountName(account.getAccountName());
        response.setBalance(account.getBalance());
        response.setFrozenAmount(account.getFrozenAmount());
        response.setAvailableBalance(account.getBalance().subtract(account.getFrozenAmount()));
        
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime monthEnd = monthStart.plusMonths(1);
        
        BigDecimal todayIn = transactionMapper.sumAmountByTypeAndTime(
            accountId, "TRANSFER_IN", todayStart, todayEnd);
        BigDecimal todayOut = transactionMapper.sumAmountByTypeAndTime(
            accountId, "TRANSFER_OUT", todayStart, todayEnd);
        BigDecimal monthIn = transactionMapper.sumAmountByTypeAndTime(
            accountId, "TRANSFER_IN", monthStart, monthEnd);
        BigDecimal monthOut = transactionMapper.sumAmountByTypeAndTime(
            accountId, "TRANSFER_OUT", monthStart, monthEnd);
        
        response.setTodayInAmount(todayIn != null ? todayIn : BigDecimal.ZERO);
        response.setTodayOutAmount(todayOut != null ? todayOut : BigDecimal.ZERO);
        response.setMonthInAmount(monthIn != null ? monthIn : BigDecimal.ZERO);
        response.setMonthOutAmount(monthOut != null ? monthOut : BigDecimal.ZERO);
        
        return response;
    }
}