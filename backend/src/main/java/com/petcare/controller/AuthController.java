package com.petcare.controller;

import com.petcare.common.ApiResponse;
import com.petcare.dto.AuthDtos;
import com.petcare.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<?> register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
        return ApiResponse.ok("注册成功", authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<?> login(@Valid @RequestBody AuthDtos.LoginRequest request, HttpSession session) {
        return ApiResponse.ok("登录成功", authService.login(request, session));
    }

    @PostMapping("/logout")
    public ApiResponse<?> logout(HttpSession session) {
        authService.logout(session);
        return ApiResponse.ok("退出成功", null);
    }

    @GetMapping("/me")
    public ApiResponse<?> me(HttpServletRequest request) {
        return ApiResponse.ok(authService.currentUser(request));
    }
}
