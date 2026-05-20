package com.patient.dto;

import lombok.Data;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class PrescriptionDTO {
    @NotNull(message = "病历ID不能为空")
    private Long recordId;
    private String doctorId;
    private String patientId;
    @NotEmpty(message = "药品列表不能为空")
    private List<PrescriptionDrugDTO> drugList;
}
