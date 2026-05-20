package com.patient.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.common.BusinessException;
import com.patient.dto.BillSettleDTO;
import com.patient.entity.Bill;
import com.patient.entity.MedicalRecord;
import com.patient.entity.Prescription;
import com.patient.entity.PrescriptionDetail;
import com.patient.mapper.*;
import com.patient.service.BillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class BillServiceImpl implements BillService {

    @Resource
    private BillMapper billMapper;
    @Resource
    private MedicalRecordMapper medicalRecordMapper;
    @Resource
    private PrescriptionMapper prescriptionMapper;
    @Resource
    private PrescriptionDetailMapper prescriptionDetailMapper;

    @Override
    @Transactional
    public Bill generateBill(String patientId, String userId) {
        // 查询未支付账单
        List<Bill> existing = billMapper.selectList(
                new LambdaQueryWrapper<Bill>()
                        .eq(Bill::getPatientId, patientId)
                        .eq(Bill::getStatus, "UNPAID"));
        if (!existing.isEmpty()) {
            throw new BusinessException("该患者已有未支付账单，请先结算");
        }

        BigDecimal total = BigDecimal.ZERO;
        List<MedicalRecord> records = medicalRecordMapper.selectList(
                new LambdaQueryWrapper<MedicalRecord>().eq(MedicalRecord::getPatientId, patientId));
        for (MedicalRecord record : records) {
            // 诊疗费
            total = total.add(new BigDecimal("50.00"));
            // 查询相关处方的药品费用
            List<Prescription> prescs = prescriptionMapper.selectList(
                    new LambdaQueryWrapper<Prescription>().eq(Prescription::getRecordId, record.getRecordId()));
            for (Prescription presc : prescs) {
                total = total.add(presc.getTotalAmount());
            }
        }

        Bill bill = new Bill();
        bill.setBillNumber("B" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        bill.setPatientId(patientId);
        bill.setTotalAmount(total);
        bill.setInsuranceAmount(BigDecimal.ZERO);
        bill.setSelfPayAmount(total);
        bill.setPaidAmount(BigDecimal.ZERO);
        bill.setStatus("UNPAID");
        bill.setGenerateUserId(userId);
        bill.setGenerateTime(LocalDateTime.now());
        billMapper.insert(bill);
        return bill;
    }

    @Override
    public Bill getByPatientId(String patientId) {
        return billMapper.selectOne(
                new LambdaQueryWrapper<Bill>()
                        .eq(Bill::getPatientId, patientId)
                        .orderByDesc(Bill::getGenerateTime)
                        .last("LIMIT 1"));
    }

    @Override
    public Bill getById(Long billId) {
        Bill bill = billMapper.selectById(billId);
        if (bill == null) {
            throw new BusinessException("账单不存在");
        }
        return bill;
    }

    @Override
    @Transactional
    public void settle(Long billId, BillSettleDTO dto, String userId) {
        Bill bill = billMapper.selectById(billId);
        if (bill == null) {
            throw new BusinessException("账单不存在");
        }
        if (!"UNPAID".equals(bill.getStatus())) {
            throw new BusinessException("该账单已结算");
        }
        bill.setPaidAmount(dto.getAmount());
        if (dto.getInsuranceAmount() != null && dto.getInsuranceAmount().compareTo(BigDecimal.ZERO) > 0) {
            bill.setInsuranceAmount(dto.getInsuranceAmount());
            bill.setSelfPayAmount(bill.getTotalAmount().subtract(dto.getInsuranceAmount()));
        }
        bill.setStatus("PAID");
        bill.setPayTime(LocalDateTime.now());
        billMapper.updateById(bill);
    }

    @Override
    @Transactional
    public void refund(Long billId, BigDecimal refundAmount, String reason) {
        Bill bill = billMapper.selectById(billId);
        if (bill == null) {
            throw new BusinessException("账单不存在");
        }
        if (!"PAID".equals(bill.getStatus())) {
            throw new BusinessException("仅已支付账单可退款");
        }
        bill.setStatus("REFUNDED");
        bill.setPaidAmount(bill.getPaidAmount().subtract(refundAmount));
        billMapper.updateById(bill);
    }

    @Override
    public Page<Bill> list(int page, int size, String status) {
        LambdaQueryWrapper<Bill> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(Bill::getStatus, status);
        }
        wrapper.orderByDesc(Bill::getGenerateTime);
        return billMapper.selectPage(new Page<>(page, size), wrapper);
    }
}
