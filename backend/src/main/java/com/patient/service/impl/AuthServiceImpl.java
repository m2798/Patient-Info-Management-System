package com.patient.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.patient.common.BusinessException;
import com.patient.dto.ChangePasswordDTO;
import com.patient.dto.LoginDTO;
import com.patient.dto.LoginResultDTO;
import com.patient.entity.OperationLog;
import com.patient.entity.SysUser;
import com.patient.mapper.OperationLogMapper;
import com.patient.mapper.SysUserMapper;
import com.patient.service.AuthService;
import com.patient.util.JwtUtil;
import com.patient.util.PasswordUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private OperationLogMapper operationLogMapper;
    @Resource
    private JwtUtil jwtUtil;

    @Override
    public LoginResultDTO login(LoginDTO loginDTO, String ip) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, loginDTO.getUsername()));
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!PasswordUtil.verify(loginDTO.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }
        if ("LOCKED".equals(user.getStatus()) || "DISABLED".equals(user.getStatus())) {
            throw new BusinessException("账号已被锁定或禁用，请联系管理员");
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getUsername(), user.getRole());

        user.setLastLoginTime(LocalDateTime.now());
        sysUserMapper.updateById(user);

        OperationLog log = new OperationLog();
        log.setUserId(user.getUserId());
        log.setOperationType("LOGIN");
        log.setTargetTable("sys_user");
        log.setTargetId(user.getUserId());
        log.setIpAddress(ip);
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);

        return new LoginResultDTO(user.getUserId(), user.getRealName(), user.getRole(), token, 86400000L);
    }

    @Override
    public void logout(String userId) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setOperationType("LOGOUT");
        log.setTargetTable("sys_user");
        log.setTargetId(userId);
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }

    @Override
    public void changePassword(String userId, ChangePasswordDTO dto) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!PasswordUtil.verify(dto.getOldPassword(), user.getPasswordHash())) {
            throw new BusinessException("旧密码错误");
        }
        user.setPasswordHash(PasswordUtil.hash(dto.getNewPassword()));
        sysUserMapper.updateById(user);

        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setOperationType("CHANGE_PASSWORD");
        log.setTargetTable("sys_user");
        log.setTargetId(userId);
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }
}
