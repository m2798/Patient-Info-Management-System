package com.patient.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.entity.OperationLog;

import java.time.LocalDateTime;

public interface LogService {
    void saveLog(OperationLog log);
    Page<OperationLog> query(String userId, LocalDateTime startTime, LocalDateTime endTime, int page, int size);
}
