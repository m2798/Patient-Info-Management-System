package com.patient.controller;

import com.patient.annotation.RequireRole;
import com.patient.common.Result;
import com.patient.dto.BillSettleDTO;
import com.patient.service.BillService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/bills")
public class BillController {

    @Resource
    private BillService billService;

    @PostMapping("/generate/{patientId}")
    @RequireRole({"FINANCE"})
    public Result<?> generate(@PathVariable String patientId, HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        return Result.ok("账单生成成功", billService.generateBill(patientId, userId));
    }

    @GetMapping("/patient/{patientId}")
    @RequireRole({"FINANCE", "ADMIN"})
    public Result<?> getByPatient(@PathVariable String patientId) {
        return Result.ok(billService.getByPatientId(patientId));
    }

    @GetMapping("/{billId}")
    @RequireRole({"FINANCE", "ADMIN"})
    public Result<?> getById(@PathVariable Long billId) {
        return Result.ok(billService.getById(billId));
    }

    @PostMapping("/{billId}/settle")
    @RequireRole({"FINANCE"})
    public Result<?> settle(@PathVariable Long billId, @Valid @RequestBody BillSettleDTO dto, HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        billService.settle(billId, dto, userId);
        return Result.ok("结算成功");
    }

    @PostMapping("/{billId}/refund")
    @RequireRole({"FINANCE"})
    public Result<?> refund(@PathVariable Long billId, @RequestBody Map<String, Object> params) {
        BigDecimal refundAmount = new BigDecimal(params.get("refundAmount").toString());
        String reason = (String) params.get("reason");
        billService.refund(billId, refundAmount, reason);
        return Result.ok("退款成功");
    }

    @GetMapping("/list")
    @RequireRole({"FINANCE", "ADMIN"})
    public Result<?> list(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "20") int size,
                          @RequestParam(required = false) String status) {
        return Result.ok(billService.list(page, size, status));
    }
}
