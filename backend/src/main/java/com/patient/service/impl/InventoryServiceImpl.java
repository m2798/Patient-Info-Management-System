package com.patient.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.common.BusinessException;
import com.patient.entity.DrugInventory;
import com.patient.mapper.DrugInventoryMapper;
import com.patient.service.InventoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Resource
    private DrugInventoryMapper drugInventoryMapper;

    @Override
    public Page<DrugInventory> list(int page, int size, String keyword, String category) {
        LambdaQueryWrapper<DrugInventory> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(DrugInventory::getDrugName, keyword);
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(DrugInventory::getCategory, category);
        }
        wrapper.orderByAsc(DrugInventory::getDrugName);
        return drugInventoryMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void check(String drugId, Integer actualStock) {
        DrugInventory drug = drugInventoryMapper.selectById(drugId);
        if (drug == null) {
            throw new BusinessException("药品不存在");
        }
        drug.setStockQty(actualStock);
        drug.setUpdateTime(LocalDateTime.now());
        drugInventoryMapper.updateById(drug);
    }

    @Override
    public Page<DrugInventory> getAlerts(int page, int size) {
        return drugInventoryMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<DrugInventory>()
                        .le(DrugInventory::getStockQty, DrugInventory::getThreshold)
                        .orderByAsc(DrugInventory::getStockQty));
    }
}
