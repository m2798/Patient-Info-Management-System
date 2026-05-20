package com.patient.controller;

import com.patient.annotation.RequireRole;
import com.patient.common.Result;
import com.patient.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    @Resource
    private ReportService reportService;

    @GetMapping("/admission")
    @RequireRole({"ADMIN", "MANAGER"})
    public Result<?> admissionReport(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                      @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.ok(reportService.admissionReport(startDate, endDate));
    }

    @GetMapping("/inventory")
    @RequireRole({"ADMIN", "MANAGER", "PHARMACIST"})
    public Result<?> inventoryReport(@RequestParam(required = false) String category) {
        return Result.ok(reportService.inventoryReport(category));
    }

    @GetMapping("/finance")
    @RequireRole({"ADMIN", "MANAGER"})
    public Result<?> financeReport(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                    @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.ok(reportService.financeReport(startDate, endDate));
    }

    @GetMapping("/patient-visit")
    @RequireRole({"ADMIN", "MANAGER"})
    public Result<?> visitReport(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                  @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.ok(reportService.visitReport(startDate, endDate));
    }
}
