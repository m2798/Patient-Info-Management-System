package com.patient.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class InsuranceClaimDTO {
    @NotNull(message = "账单ID不能为空")
    private Long billId;
    @NotNull(message = "索赔金额不能为空")
    private BigDecimal claimAmount;
    private String materials;
}
