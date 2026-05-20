package com.patient.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("drug_inventory")
public class DrugInventory {
    @TableId
    private String drugId;
    private String drugName;
    private String category;
    private String specification;
    private String unit;
    private Integer stockQty;
    private Integer threshold;
    private BigDecimal unitPrice;
    private String location;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
