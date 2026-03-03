package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.ChangePasswordRequest;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.UserInfoResponse;
import com.example.demo.entity.User;
import com.example.demo.service.OperationLogService;
import com.example.demo.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private OperationLogService operationLogService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request, 
                                              HttpServletRequest httpRequest) {
        User user = userService.login(request.getUsername(), request.getPassword());
        
        httpRequest.getSession().setAttribute("userId", user.getId());
        httpRequest.getSession().setAttribute("username", user.getUsername());
        
        operationLogService.log(user.getId(), user.getUsername(), "LOGIN", "AUTH", 
            "用户登录", getClientIp(httpRequest));
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", httpRequest.getSession().getId());
        
        UserInfoResponse userInfo = userService.getCurrentUser(user.getId());
        data.put("userInfo", userInfo);
        
        return Result.success(data);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        String username = (String) httpRequest.getSession().getAttribute("username");
        
        if (userId != null && username != null) {
            operationLogService.log(userId, username, "LOGOUT", "AUTH", 
                "用户登出", getClientIp(httpRequest));
        }
        
        httpRequest.getSession().invalidate();
        return Result.success("登出成功", null);
    }

    @GetMapping("/info")
    public Result<UserInfoResponse> info(HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        UserInfoResponse userInfo = userService.getCurrentUser(userId);
        return Result.success(userInfo);
    }

    @PostMapping("/password")
    public Result<Void> changePassword(@RequestBody ChangePasswordRequest request,
                                        HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getSession().getAttribute("userId");
        String username = (String) httpRequest.getSession().getAttribute("username");
        
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        userService.changePassword(userId, request);
        
        operationLogService.log(userId, username, "CHANGE_PASSWORD", "AUTH", 
            "修改密码", getClientIp(httpRequest));
        
        return Result.success("密码修改成功", null);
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