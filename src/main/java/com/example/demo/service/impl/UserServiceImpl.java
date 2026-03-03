package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.BusinessException;
import com.example.demo.common.ErrorCode;
import com.example.demo.dto.ChangePasswordRequest;
import com.example.demo.dto.UserInfoResponse;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User login(String username, String password) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = this.getOne(wrapper);
        
        if (user == null) {
            throw BusinessException.of(ErrorCode.USERNAME_PASSWORD_ERROR, "用户名或密码错误");
        }
        
        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!encryptedPassword.equals(user.getPassword())) {
            throw BusinessException.of(ErrorCode.USERNAME_PASSWORD_ERROR, "用户名或密码错误");
        }
        
        if (user.getStatus() == 0) {
            throw BusinessException.of(ErrorCode.ACCOUNT_DISABLED, "账户已被禁用");
        }
        
        user.setLastLoginTime(LocalDateTime.now());
        this.updateById(user);
        
        return user;
    }

    @Override
    public UserInfoResponse getCurrentUser(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw BusinessException.of(ErrorCode.NOT_FOUND, "用户不存在");
        }
        
        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setPhone(user.getPhone());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setLastLoginTime(user.getLastLoginTime() != null ? 
            user.getLastLoginTime().toString() : null);
        return response;
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = this.getById(userId);
        if (user == null) {
            throw BusinessException.of(ErrorCode.NOT_FOUND, "用户不存在");
        }
        
        String encryptedOldPassword = DigestUtils.md5DigestAsHex(request.getOldPassword().getBytes());
        if (!encryptedOldPassword.equals(user.getPassword())) {
            throw BusinessException.of(ErrorCode.OLD_PASSWORD_ERROR, "原密码错误");
        }
        
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw BusinessException.of(ErrorCode.BAD_REQUEST, "两次密码输入不一致");
        }
        
        String encryptedNewPassword = DigestUtils.md5DigestAsHex(request.getNewPassword().getBytes());
        user.setPassword(encryptedNewPassword);
        user.setUpdatedAt(LocalDateTime.now());
        this.updateById(user);
    }
}