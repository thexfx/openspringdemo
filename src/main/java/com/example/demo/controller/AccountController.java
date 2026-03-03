package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.AccountOverviewResponse;
import com.example.demo.entity.Account;
import com.example.demo.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @GetMapping
    public Result<List<Account>> list(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        List<Account> accounts = accountService.getAccountsByUserId(userId);
        return Result.success(accounts);
    }

    @GetMapping("/{id}")
    public Result<Account> getById(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        Account account = accountService.getById(id);
        if (account == null) {
            return Result.error(404, "账户不存在");
        }
        return Result.success(account);
    }

    @GetMapping("/{id}/balance")
    public Result<Map<String, Object>> getBalance(@PathVariable Long id, 
                                                   HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        Account account = accountService.getById(id);
        if (account == null) {
            return Result.error(404, "账户不存在");
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("accountId", account.getId());
        data.put("accountNo", account.getAccountNo());
        data.put("balance", account.getBalance());
        data.put("frozenAmount", account.getFrozenAmount());
        data.put("availableBalance", account.getBalance().subtract(account.getFrozenAmount()));
        data.put("currency", account.getCurrency());
        
        return Result.success(data);
    }

    @GetMapping("/{id}/overview")
    public Result<AccountOverviewResponse> getOverview(@PathVariable Long id,
                                                        HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        AccountOverviewResponse overview = accountService.getAccountOverview(id);
        if (overview == null) {
            return Result.error(404, "账户不存在");
        }
        return Result.success(overview);
    }
}