package com.patient.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("doctor_schedule")
public class DoctorSchedule {
    @TableId(type = IdType.AUTO)
    private Long scheduleId;
    private String doctorId;
    private LocalDate workDate;
    private String timeSlot;
    private Integer maxAppointments;
    private Integer currentAppointments;
    private Boolean isAvailable;
    private LocalDateTime createTime;
}
