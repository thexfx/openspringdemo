package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.dto.AccountOverviewResponse;
import com.example.demo.entity.Account;

import java.util.List;

public interface AccountService extends IService<Account> {
    List<Account> getAccountsByUserId(Long userId);
    AccountOverviewResponse getAccountOverview(Long accountId);
}