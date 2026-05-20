package com.patient.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("bill")
public class Bill {
    @TableId(type = IdType.AUTO)
    private Long billId;
    private String billNumber;
    private String patientId;
    private Long recordId;
    private BigDecimal totalAmount;
    private BigDecimal insuranceAmount;
    private BigDecimal selfPayAmount;
    private BigDecimal paidAmount;
    private String status;
    private String generateUserId;
    private LocalDateTime generateTime;
    private LocalDateTime payTime;
}
