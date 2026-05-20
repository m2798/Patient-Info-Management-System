package com.patient.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("insurance_claim")
public class InsuranceClaim {
    @TableId(type = IdType.AUTO)
    private Long claimId;
    private Long billId;
    private String patientId;
    private String claimNumber;
    private BigDecimal claimAmount;
    private String claimMaterials;
    private String status;
    private LocalDateTime submitTime;
    private LocalDateTime responseTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
