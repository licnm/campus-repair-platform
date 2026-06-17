package com.repair.controller;

import com.repair.common.JwtUtil;
import com.repair.common.Result;
import com.repair.dto.LoginDto;
import com.repair.dto.RegisterDto;
import com.repair.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 认证控制器
 * 处理用户登录和注册
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDto loginDto) {
        Map<String, Object> userInfo = userService.login(loginDto);
        String token = jwtUtil.generateToken(loginDto.getUsername());
        userInfo.put("token", token);
        return Result.success("登录成功", userInfo);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDto registerDto) {
        userService.register(registerDto);
        return Result.success("注册成功");
    }
}
