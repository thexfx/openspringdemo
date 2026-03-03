package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.OperationLog;

public interface OperationLogService extends IService<OperationLog> {
    void log(Long userId, String username, String operation, String module, String description, String ipAddress);
    IPage<OperationLog> getPage(Page<OperationLog> page, Long userId, String module);
}