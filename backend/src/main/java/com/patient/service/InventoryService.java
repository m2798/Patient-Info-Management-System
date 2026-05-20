package com.patient.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.entity.DrugInventory;

public interface InventoryService {
    Page<DrugInventory> list(int page, int size, String keyword, String category);
    void check(String drugId, Integer actualStock);
    Page<DrugInventory> getAlerts(int page, int size);
}
