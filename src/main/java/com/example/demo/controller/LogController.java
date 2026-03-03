package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.PageResult;
import com.example.demo.common.Result;
import com.example.demo.entity.OperationLog;
import com.example.demo.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/logs")
public class LogController {

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping
    public Result<PageResult<OperationLog>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String module,
            HttpServletRequest httpRequest) {
        
        Long currentUserId = (Long) httpRequest.getSession().getAttribute("userId");
        if (currentUserId == null) {
            return Result.error(401, "未登录");
        }
        
        Page<OperationLog> pageParam = new Page<>(page, size);
        IPage<OperationLog> result = operationLogService.getPage(pageParam, userId, module);
        
        PageResult<OperationLog> pageResult = PageResult.of(
            result.getTotal(), page, size, result.getRecords());
        
        return Result.success(pageResult);
    }
}