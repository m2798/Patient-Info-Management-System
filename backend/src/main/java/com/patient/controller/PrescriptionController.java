package com.patient.controller;

import com.patient.annotation.RequireRole;
import com.patient.common.Result;
import com.patient.dto.PrescriptionDTO;
import com.patient.service.PrescriptionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/prescriptions")
public class PrescriptionController {

    @Resource
    private PrescriptionService prescriptionService;

    @PostMapping
    @RequireRole({"DOCTOR"})
    public Result<?> create(@Valid @RequestBody PrescriptionDTO dto, HttpServletRequest request) {
        String doctorId = (String) request.getAttribute("userId");
        return Result.ok("处方开具成功", prescriptionService.create(dto, doctorId));
    }

    @PutMapping("/{prescId}/check")
    @RequireRole({"PHARMACIST"})
    public Result<?> check(@PathVariable Long prescId, @RequestBody Map<String, String> params) {
        prescriptionService.check(prescId, params.get("status"), params.get("userId"));
        return Result.ok("处方核对完成");
    }

    @GetMapping("/{prescId}")
    @RequireRole({"DOCTOR", "PHARMACIST", "NURSE", "ADMIN"})
    public Result<?> getDetail(@PathVariable Long prescId) {
        return Result.ok(prescriptionService.getDetail(prescId));
    }

    @GetMapping("/patient/{patientId}")
    @RequireRole({"DOCTOR", "PHARMACIST", "NURSE", "ADMIN"})
    public Result<?> getByPatientId(@PathVariable String patientId,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        return Result.ok(prescriptionService.getByPatientId(patientId, page, size));
    }
}
