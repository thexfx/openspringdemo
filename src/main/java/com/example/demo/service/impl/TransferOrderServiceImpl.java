package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.BusinessException;
import com.example.demo.common.ErrorCode;
import com.example.demo.dto.TransferRequest;
import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.TransferOrder;
import com.example.demo.mapper.TransferOrderMapper;
import com.example.demo.service.AccountService;
import com.example.demo.service.TransactionService;
import com.example.demo.service.TransferOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Service
public class TransferOrderServiceImpl extends ServiceImpl<TransferOrderMapper, TransferOrder> implements TransferOrderService {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Override
    @Transactional
    public TransferOrder createOrder(Long userId, TransferRequest request) {
        Account account = accountService.getById(request.getFromAccountId());
        if (account == null) {
            throw BusinessException.of(ErrorCode.ACCOUNT_NOT_FOUND, "转出账户不存在");
        }
        
        if (account.getStatus() == 2) {
            throw BusinessException.of(ErrorCode.ACCOUNT_FROZEN, "转出账户已冻结");
        }
        
        BigDecimal availableBalance = account.getBalance().subtract(account.getFrozenAmount());
        if (availableBalance.compareTo(request.getAmount()) < 0) {
            throw BusinessException.of(ErrorCode.INSUFFICIENT_BALANCE, "账户余额不足");
        }
        
        if (request.getAmount().compareTo(account.getSingleLimit()) > 0) {
            throw BusinessException.of(ErrorCode.EXCEED_SINGLE_LIMIT, "转账金额超过单笔限额");
        }
        
        BigDecimal todayAmount = getTodayTransferAmount(account.getId());
        if (todayAmount.add(request.getAmount()).compareTo(account.getDailyLimit()) > 0) {
            throw BusinessException.of(ErrorCode.EXCEED_DAILY_LIMIT, "转账金额超过日累计限额");
        }
        
        TransferOrder order = new TransferOrder();
        order.setOrderNo(generateOrderNo("TRF"));
        order.setFromAccountId(account.getId());
        order.setFromAccountNo(account.getAccountNo());
        order.setToAccountNo(request.getToAccountNo());
        order.setToAccountName(request.getToAccountName());
        order.setToBankName(request.getToBankName());
        order.setAmount(request.getAmount());
        order.setPurpose(request.getPurpose());
        order.setRemark(request.getRemark());
        order.setStatus(1);
        order.setApplicantId(userId);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        this.save(order);
        return order;
    }

    @Override
    @Transactional
    public TransferOrder approve(Long orderId, Long userId, String remark) {
        TransferOrder order = this.getById(orderId);
        if (order == null) {
            throw BusinessException.of(ErrorCode.TRANSFER_ORDER_NOT_FOUND, "转账订单不存在");
        }
        
        if (order.getStatus() != 1) {
            throw BusinessException.of(ErrorCode.TRANSFER_ORDER_STATUS_ERROR, "订单状态不允许此操作");
        }
        
        Account account = accountService.getById(order.getFromAccountId());
        if (account == null) {
            throw BusinessException.of(ErrorCode.ACCOUNT_NOT_FOUND, "转出账户不存在");
        }
        
        BigDecimal availableBalance = account.getBalance().subtract(account.getFrozenAmount());
        if (availableBalance.compareTo(order.getAmount()) < 0) {
            throw BusinessException.of(ErrorCode.INSUFFICIENT_BALANCE, "账户余额不足");
        }
        
        BigDecimal balanceBefore = account.getBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(order.getAmount());
        account.setBalance(balanceAfter);
        account.setUpdatedAt(LocalDateTime.now());
        accountService.updateById(account);
        
        Transaction transaction = new Transaction();
        transaction.setTransactionNo(generateOrderNo("TXN"));
        transaction.setAccountId(account.getId());
        transaction.setTransactionType("TRANSFER_OUT");
        transaction.setAmount(order.getAmount());
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setCounterAccountNo(order.getToAccountNo());
        transaction.setCounterAccountName(order.getToAccountName());
        transaction.setPurpose(order.getPurpose());
        transaction.setStatus(1);
        transaction.setOperatorId(userId);
        transaction.setCreatedAt(LocalDateTime.now());
        transactionService.save(transaction);
        
        order.setStatus(4);
        order.setApproverId(userId);
        order.setApproveTime(LocalDateTime.now());
        order.setRemark(remark);
        order.setUpdatedAt(LocalDateTime.now());
        this.updateById(order);
        
        return order;
    }

    @Override
    @Transactional
    public TransferOrder reject(Long orderId, Long userId, String remark) {
        TransferOrder order = this.getById(orderId);
        if (order == null) {
            throw BusinessException.of(ErrorCode.TRANSFER_ORDER_NOT_FOUND, "转账订单不存在");
        }
        
        if (order.getStatus() != 1) {
            throw BusinessException.of(ErrorCode.TRANSFER_ORDER_STATUS_ERROR, "订单状态不允许此操作");
        }
        
        order.setStatus(3);
        order.setApproverId(userId);
        order.setApproveTime(LocalDateTime.now());
        order.setRemark(remark);
        order.setUpdatedAt(LocalDateTime.now());
        this.updateById(order);
        
        return order;
    }

    @Override
    @Transactional
    public TransferOrder cancel(Long orderId, Long userId) {
        TransferOrder order = this.getById(orderId);
        if (order == null) {
            throw BusinessException.of(ErrorCode.TRANSFER_ORDER_NOT_FOUND, "转账订单不存在");
        }
        
        if (order.getStatus() != 1) {
            throw BusinessException.of(ErrorCode.TRANSFER_ORDER_STATUS_ERROR, "订单状态不允许此操作");
        }
        
        order.setStatus(5);
        order.setUpdatedAt(LocalDateTime.now());
        this.updateById(order);
        
        return order;
    }

    @Override
    public IPage<TransferOrder> getPage(Page<TransferOrder> page, Long userId, Integer status) {
        LambdaQueryWrapper<TransferOrder> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(TransferOrder::getStatus, status);
        }
        
        wrapper.orderByDesc(TransferOrder::getCreatedAt);
        return this.page(page, wrapper);
    }

    @Override
    public BigDecimal getTodayTransferAmount(Long accountId) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        return baseMapper.sumTodayTransferAmount(accountId, todayStart, todayEnd);
    }

    private String generateOrderNo(String prefix) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomStr = String.format("%04d", new Random().nextInt(10000));
        return prefix + dateStr + randomStr;
    }
}