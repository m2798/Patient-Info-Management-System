package com.patient.controller;

import com.patient.common.Result;
import com.patient.dto.ChangePasswordDTO;
import com.patient.dto.LoginDTO;
import com.patient.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        return Result.ok("登录成功", authService.login(loginDTO, ip));
    }

    @PostMapping("/logout")
    public Result<?> logout(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        authService.logout(userId);
        return Result.ok("退出成功");
    }

    @PutMapping("/password")
    public Result<?> changePassword(@Valid @RequestBody ChangePasswordDTO dto, HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        authService.changePassword(userId, dto);
        return Result.ok("密码修改成功");
    }
}
