package com.patient.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("prescription")
public class Prescription {
    @TableId(type = IdType.AUTO)
    private Long prescId;
    private Long recordId;
    private String patientId;
    private String doctorId;
    private LocalDateTime prescDate;
    private String status;
    private BigDecimal totalAmount;
    private String checkUserId;
    private LocalDateTime checkTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
