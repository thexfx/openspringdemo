package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.PageResult;
import com.example.demo.common.Result;
import com.example.demo.dto.ApproveRequest;
import com.example.demo.dto.TransferRequest;
import com.example.demo.entity.TransferOrder;
import com.example.demo.service.OperationLogService;
import com.example.demo.service.TransferOrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    @Autowired
    private TransferOrderService transferOrderService;

    @Autowired
    private OperationLogService operationLogService;

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody TransferRequest request,
                                               HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        String username = (String) httpRequest.getSession().getAttribute("username");
        
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        TransferOrder order = transferOrderService.createOrder(userId, request);
        
        operationLogService.log(userId, username, "CREATE_TRANSFER", "TRANSFER",
            "创建转账订单: " + order.getOrderNo() + ", 金额: " + order.getAmount(),
            getClientIp(httpRequest));
        
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("status", order.getStatus());
        
        return Result.success(data);
    }

    @GetMapping
    public Result<PageResult<TransferOrder>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Integer status,
            HttpServletRequest httpRequest) {
        
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        Page<TransferOrder> pageParam = new Page<>(page, size);
        IPage<TransferOrder> result = transferOrderService.getPage(pageParam, userId, status);
        
        PageResult<TransferOrder> pageResult = PageResult.of(
            result.getTotal(), page, size, result.getRecords());
        
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<TransferOrder> getById(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        TransferOrder order = transferOrderService.getById(id);
        if (order == null) {
            return Result.error(404, "转账订单不存在");
        }
        return Result.success(order);
    }

    @PostMapping("/{id}/approve")
    public Result<Map<String, Object>> approve(@PathVariable Long id,
                                                @RequestBody ApproveRequest request,
                                                HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        String username = (String) httpRequest.getSession().getAttribute("username");
        
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        TransferOrder order = transferOrderService.approve(id, userId, request.getRemark());
        
        operationLogService.log(userId, username, "APPROVE_TRANSFER", "TRANSFER",
            "审批通过转账订单: " + order.getOrderNo(), getClientIp(httpRequest));
        
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("status", order.getStatus());
        
        return Result.success(data);
    }

    @PostMapping("/{id}/reject")
    public Result<Map<String, Object>> reject(@PathVariable Long id,
                                               @RequestBody ApproveRequest request,
                                               HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        String username = (String) httpRequest.getSession().getAttribute("username");
        
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        TransferOrder order = transferOrderService.reject(id, userId, request.getRemark());
        
        operationLogService.log(userId, username, "REJECT_TRANSFER", "TRANSFER",
            "审批拒绝转账订单: " + order.getOrderNo(), getClientIp(httpRequest));
        
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("status", order.getStatus());
        
        return Result.success(data);
    }

    @PostMapping("/{id}/cancel")
    public Result<Map<String, Object>> cancel(@PathVariable Long id,
                                               HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        String username = (String) httpRequest.getSession().getAttribute("username");
        
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        TransferOrder order = transferOrderService.cancel(id, userId);
        
        operationLogService.log(userId, username, "CANCEL_TRANSFER", "TRANSFER",
            "取消转账订单: " + order.getOrderNo(), getClientIp(httpRequest));
        
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("status", order.getStatus());
        
        return Result.success(data);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}