package com.patient.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.entity.SysUser;

public interface UserService {
    Page<SysUser> listByRole(String role, int page, int size);
    void updateStatus(String userId, String status);
}
