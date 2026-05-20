package com.patient.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class MedicalRecordDTO {
    private Long recordId;
    @NotBlank(message = "患者ID不能为空")
    private String patientId;
    private String doctorId;
    private Long appointmentId;
    @NotNull(message = "就诊时间不能为空")
    private LocalDateTime visitDate;
    private String chiefComplaint;
    private String diagnosis;
    private String treatmentPlan;
    private String vitalSigns;
}
