package com.patient.controller;

import com.patient.annotation.RequireRole;
import com.patient.common.Result;
import com.patient.dto.AppointmentCancelDTO;
import com.patient.dto.AppointmentDTO;
import com.patient.service.AppointmentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    @Resource
    private AppointmentService appointmentService;

    @PostMapping
    @RequireRole({"RECEPTIONIST", "ADMIN"})
    public Result<?> create(@Valid @RequestBody AppointmentDTO dto) {
        return Result.ok("预约创建成功", appointmentService.create(dto));
    }

    @PutMapping("/{appointId}")
    @RequireRole({"DOCTOR", "ADMIN"})
    public Result<?> adjust(@PathVariable Long appointId, @RequestBody AppointmentDTO dto) {
        return Result.ok("预约调整成功", appointmentService.adjust(appointId, dto));
    }

    @DeleteMapping("/{appointId}")
    @RequireRole({"RECEPTIONIST", "ADMIN"})
    public Result<?> cancel(@PathVariable Long appointId, @RequestBody(required = false) AppointmentCancelDTO dto) {
        String reason = dto != null ? dto.getReason() : "用户取消";
        appointmentService.cancel(appointId, reason);
        return Result.ok("预约已取消");
    }

    @GetMapping("/{appointId}")
    @RequireRole({"RECEPTIONIST", "DOCTOR", "ADMIN"})
    public Result<?> getById(@PathVariable Long appointId) {
        return Result.ok(appointmentService.getById(appointId));
    }

    @GetMapping("/doctor/{doctorId}")
    @RequireRole({"RECEPTIONIST", "DOCTOR", "NURSE", "ADMIN"})
    public Result<?> getDoctorSchedule(@PathVariable String doctorId,
                                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.ok(appointmentService.getDoctorSchedule(doctorId, date));
    }

    @GetMapping("/patient/{patientId}")
    @RequireRole({"RECEPTIONIST", "DOCTOR", "NURSE", "ADMIN"})
    public Result<?> getPatientAppointments(@PathVariable String patientId,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        return Result.ok(appointmentService.getPatientAppointments(patientId, page, size));
    }
}
