package com.patient.controller;

import com.patient.annotation.RequireRole;
import com.patient.common.Result;
import com.patient.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Resource
    private UserService userService;

    @GetMapping("/role/{role}")
    @RequireRole({"ADMIN"})
    public Result<?> listByRole(@PathVariable String role,
                                 @RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "20") int size) {
        return Result.ok(userService.listByRole(role, page, size));
    }

    @PutMapping("/{userId}/status")
    @RequireRole({"ADMIN"})
    public Result<?> updateStatus(@PathVariable String userId, @RequestBody Map<String, String> params) {
        userService.updateStatus(userId, params.get("status"));
        return Result.ok("状态更新成功");
    }
}
