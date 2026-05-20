package com.patient.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class InventoryCheckDTO {
    @NotBlank(message = "药品ID不能为空")
    private String drugId;
    @NotNull(message = "实际库存不能为空")
    private Integer actualStock;
    private String remark;
}
