package com.patient.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId
    private String userId;
    private String username;
    private String passwordHash;
    private String realName;
    private String department;
    private String phone;
    private String role;
    private String status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
}
