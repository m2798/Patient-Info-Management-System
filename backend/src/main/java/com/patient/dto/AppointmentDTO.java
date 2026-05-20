package com.patient.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class AppointmentDTO {
    private Long appointId;
    @NotBlank(message = "患者ID不能为空")
    private String patientId;
    @NotBlank(message = "医生ID不能为空")
    private String doctorId;
    @NotNull(message = "预约日期不能为空")
    private LocalDate scheduleDate;
    @NotBlank(message = "预约时段不能为空")
    private String timeSlot;
    private String status;
    private String remark;
}
