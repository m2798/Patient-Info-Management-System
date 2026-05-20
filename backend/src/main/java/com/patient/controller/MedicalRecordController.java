package com.patient.controller;

import com.patient.annotation.RequireRole;
import com.patient.common.Result;
import com.patient.dto.MedicalRecordDTO;
import com.patient.service.MedicalRecordService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/medical/records")
public class MedicalRecordController {

    @Resource
    private MedicalRecordService medicalRecordService;

    @PostMapping
    @RequireRole({"DOCTOR"})
    public Result<?> create(@Valid @RequestBody MedicalRecordDTO dto, HttpServletRequest request) {
        String doctorId = (String) request.getAttribute("userId");
        return Result.ok("医疗记录创建成功", medicalRecordService.create(dto, doctorId));
    }

    @PutMapping("/{recordId}")
    @RequireRole({"DOCTOR"})
    public Result<?> update(@PathVariable Long recordId, @RequestBody MedicalRecordDTO dto, HttpServletRequest request) {
        String doctorId = (String) request.getAttribute("userId");
        return Result.ok("医疗记录更新成功", medicalRecordService.update(recordId, dto, doctorId));
    }

    @GetMapping("/{recordId}")
    @RequireRole({"DOCTOR", "NURSE", "ADMIN"})
    public Result<?> getById(@PathVariable Long recordId) {
        return Result.ok(medicalRecordService.getById(recordId));
    }

    @GetMapping("/patient/{patientId}")
    @RequireRole({"DOCTOR", "NURSE", "ADMIN"})
    public Result<?> getByPatientId(@PathVariable String patientId,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        return Result.ok(medicalRecordService.getByPatientId(patientId, page, size));
    }

    @DeleteMapping("/{recordId}")
    @RequireRole({"ADMIN"})
    public Result<?> delete(@PathVariable Long recordId) {
        medicalRecordService.delete(recordId);
        return Result.ok("医疗记录已删除");
    }
}
