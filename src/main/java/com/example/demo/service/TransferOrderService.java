package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.dto.TransferRequest;
import com.example.demo.entity.TransferOrder;

import java.math.BigDecimal;

public interface TransferOrderService extends IService<TransferOrder> {
    TransferOrder createOrder(Long userId, TransferRequest request);
    TransferOrder approve(Long orderId, Long userId, String remark);
    TransferOrder reject(Long orderId, Long userId, String remark);
    TransferOrder cancel(Long orderId, Long userId);
    IPage<TransferOrder> getPage(Page<TransferOrder> page, Long userId, Integer status);
    BigDecimal getTodayTransferAmount(Long accountId);
}