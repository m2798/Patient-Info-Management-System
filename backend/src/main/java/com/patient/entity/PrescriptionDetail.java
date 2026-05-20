package com.patient.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("prescription_detail")
public class PrescriptionDetail {
    @TableId(type = IdType.AUTO)
    private Long detailId;
    private Long prescId;
    private String drugId;
    private String dosage;
    private String frequency;
    private Integer duration;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}
