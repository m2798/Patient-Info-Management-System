package com.patient.controller;

import com.patient.annotation.RequireRole;
import com.patient.common.Result;
import com.patient.dto.PatientDTO;
import com.patient.service.PatientService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/patients")
public class PatientController {

    @Resource
    private PatientService patientService;

    @PostMapping
    @RequireRole({"RECEPTIONIST", "ADMIN"})
    public Result<?> create(@Valid @RequestBody PatientDTO dto) {
        return Result.ok("患者档案创建成功", patientService.create(dto));
    }

    @PutMapping("/{patientId}")
    @RequireRole({"RECEPTIONIST", "DOCTOR", "ADMIN"})
    public Result<?> update(@PathVariable String patientId, @RequestBody PatientDTO dto) {
        return Result.ok("患者档案更新成功", patientService.update(patientId, dto));
    }

    @GetMapping("/{patientId}")
    @RequireRole({"RECEPTIONIST", "DOCTOR", "NURSE", "PHARMACIST", "FINANCE", "ADMIN"})
    public Result<?> getById(@PathVariable String patientId) {
        return Result.ok(patientService.getById(patientId));
    }

    @GetMapping("/list")
    @RequireRole({"RECEPTIONIST", "DOCTOR", "ADMIN"})
    public Result<?> list(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "20") int size,
                          @RequestParam(required = false) String name,
                          @RequestParam(required = false) String status) {
        return Result.ok(patientService.list(page, size, name, status));
    }

    @DeleteMapping("/{patientId}")
    @RequireRole({"ADMIN"})
    public Result<?> delete(@PathVariable String patientId) {
        patientService.delete(patientId);
        return Result.ok("患者档案已注销");
    }
}
