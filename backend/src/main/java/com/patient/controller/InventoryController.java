package com.patient.controller;

import com.patient.annotation.RequireRole;
import com.patient.common.Result;
import com.patient.dto.InventoryCheckDTO;
import com.patient.service.InventoryService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    @Resource
    private InventoryService inventoryService;

    @GetMapping
    @RequireRole({"PHARMACIST", "DOCTOR", "NURSE", "ADMIN"})
    public Result<?> list(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "20") int size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String category) {
        return Result.ok(inventoryService.list(page, size, keyword, category));
    }

    @PostMapping("/check")
    @RequireRole({"PHARMACIST", "ADMIN"})
    public Result<?> check(@Valid @RequestBody InventoryCheckDTO dto) {
        inventoryService.check(dto.getDrugId(), dto.getActualStock());
        return Result.ok("库存盘点完成");
    }

    @GetMapping("/alert")
    @RequireRole({"PHARMACIST", "ADMIN"})
    public Result<?> alerts(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "20") int size) {
        return Result.ok(inventoryService.getAlerts(page, size));
    }
}
