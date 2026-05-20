package com.patient.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.common.BusinessException;
import com.patient.dto.PrescriptionDTO;
import com.patient.dto.PrescriptionDrugDTO;
import com.patient.entity.*;
import com.patient.mapper.*;
import com.patient.service.PrescriptionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    @Resource
    private PrescriptionMapper prescriptionMapper;
    @Resource
    private PrescriptionDetailMapper prescriptionDetailMapper;
    @Resource
    private DrugInventoryMapper drugInventoryMapper;
    @Resource
    private MedicalRecordMapper medicalRecordMapper;
    @Resource
    private OperationLogMapper operationLogMapper;

    @Override
    @Transactional
    public Prescription create(PrescriptionDTO dto, String doctorId) {
        MedicalRecord record = medicalRecordMapper.selectById(dto.getRecordId());
        if (record == null) {
            throw new BusinessException("病历不存在");
        }

        Prescription presc = new Prescription();
        presc.setRecordId(dto.getRecordId());
        presc.setPatientId(record.getPatientId());
        presc.setDoctorId(doctorId);
        presc.setPrescDate(LocalDateTime.now());
        presc.setStatus("PRESCRIBED");
        presc.setCreateTime(LocalDateTime.now());
        presc.setUpdateTime(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        for (PrescriptionDrugDTO drug : dto.getDrugList()) {
            DrugInventory inventory = drugInventoryMapper.selectById(drug.getDrugId());
            if (inventory == null) {
                throw new BusinessException("药品 " + drug.getDrugId() + " 不存在");
            }
            if (inventory.getStockQty() < drug.getQuantity()) {
                throw new BusinessException("药品 " + inventory.getDrugName() + " 库存不足");
            }
            BigDecimal subtotal = inventory.getUnitPrice().multiply(BigDecimal.valueOf(drug.getQuantity()));
            total = total.add(subtotal);
        }
        presc.setTotalAmount(total);
        prescriptionMapper.insert(presc);

        for (PrescriptionDrugDTO drug : dto.getDrugList()) {
            DrugInventory inventory = drugInventoryMapper.selectById(drug.getDrugId());
            PrescriptionDetail detail = new PrescriptionDetail();
            detail.setPrescId(presc.getPrescId());
            detail.setDrugId(drug.getDrugId());
            detail.setDosage(drug.getDosage());
            detail.setFrequency(drug.getFrequency());
            detail.setDuration(drug.getDuration());
            detail.setQuantity(drug.getQuantity());
            detail.setUnitPrice(inventory.getUnitPrice());
            detail.setSubtotal(inventory.getUnitPrice().multiply(BigDecimal.valueOf(drug.getQuantity())));
            prescriptionDetailMapper.insert(detail);

            inventory.setStockQty(inventory.getStockQty() - drug.getQuantity());
            drugInventoryMapper.updateById(inventory);
        }

        return presc;
    }

    @Override
    @Transactional
    public void check(Long prescId, String status, String userId) {
        Prescription presc = prescriptionMapper.selectById(prescId);
        if (presc == null) {
            throw new BusinessException("处方不存在");
        }
        presc.setStatus(status);
        presc.setCheckUserId(userId);
        presc.setCheckTime(LocalDateTime.now());
        presc.setUpdateTime(LocalDateTime.now());
        prescriptionMapper.updateById(presc);
    }

    @Override
    public Prescription getDetail(Long prescId) {
        Prescription presc = prescriptionMapper.selectById(prescId);
        if (presc == null) {
            throw new BusinessException("处方不存在");
        }
        return presc;
    }

    @Override
    public Page<Prescription> getByPatientId(String patientId, int page, int size) {
        return prescriptionMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Prescription>()
                        .eq(Prescription::getPatientId, patientId)
                        .orderByDesc(Prescription::getCreateTime));
    }
}
