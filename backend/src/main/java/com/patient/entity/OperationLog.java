package com.patient.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long logId;
    private String userId;
    private String operationType;
    private String targetTable;
    private String targetId;
    private String oldValue;
    private String newValue;
    private String ipAddress;
    private String traceId;
    private LocalDateTime createTime;
}
