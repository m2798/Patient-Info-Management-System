package com.patient.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("medication_record")
public class MedicationRecord {
    @TableId(type = IdType.AUTO)
    private Long medId;
    private Long prescId;
    private String patientId;
    private String drugId;
    private LocalDateTime administerTime;
    private String dosageTaken;
    private String administeredBy;
    private String remark;
    private LocalDateTime createTime;
}
