package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.dto.ChangePasswordRequest;
import com.example.demo.dto.UserInfoResponse;
import com.example.demo.entity.User;

public interface UserService extends IService<User> {
    User login(String username, String password);
    UserInfoResponse getCurrentUser(Long userId);
    void changePassword(Long userId, ChangePasswordRequest request);
}