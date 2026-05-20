package com.patient.dto;

import lombok.Data;

@Data
public class PrescriptionDrugDTO {
    private String drugId;
    private String dosage;
    private String frequency;
    private Integer duration;
    private Integer quantity;
}
