package com.patient.controller;

import com.patient.annotation.RequireRole;
import com.patient.common.Result;
import com.patient.dto.InsuranceClaimDTO;
import com.patient.service.InsuranceService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/insurance")
public class InsuranceController {

    @Resource
    private InsuranceService insuranceService;

    @PostMapping("/claim")
    @RequireRole({"FINANCE"})
    public Result<?> submit(@Valid @RequestBody InsuranceClaimDTO dto, HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        return Result.ok("保险索赔提交成功", insuranceService.submit(dto, userId));
    }

    @GetMapping("/claim/{claimId}")
    @RequireRole({"FINANCE", "ADMIN"})
    public Result<?> getById(@PathVariable Long claimId) {
        return Result.ok(insuranceService.getById(claimId));
    }

    @PutMapping("/claim/{claimId}/callback")
    @RequireRole({"FINANCE", "ADMIN"})
    public Result<?> callback(@PathVariable Long claimId, @RequestBody Map<String, Object> params) {
        String status = (String) params.get("status");
        BigDecimal amount = params.get("amount") != null ? new BigDecimal(params.get("amount").toString()) : null;
        String remark = (String) params.get("remark");
        insuranceService.callback(claimId, status, amount, remark);
        return Result.ok("索赔状态更新成功");
    }
}
