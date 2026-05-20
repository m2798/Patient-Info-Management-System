package com.patient.service.impl;

import com.patient.common.BusinessException;
import com.patient.dto.InsuranceClaimDTO;
import com.patient.entity.Bill;
import com.patient.entity.InsuranceClaim;
import com.patient.mapper.BillMapper;
import com.patient.mapper.InsuranceClaimMapper;
import com.patient.service.InsuranceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class InsuranceServiceImpl implements InsuranceService {

    @Resource
    private InsuranceClaimMapper insuranceClaimMapper;
    @Resource
    private BillMapper billMapper;

    @Override
    @Transactional
    public InsuranceClaim submit(InsuranceClaimDTO dto, String userId) {
        Bill bill = billMapper.selectById(dto.getBillId());
        if (bill == null) {
            throw new BusinessException("账单不存在");
        }

        InsuranceClaim claim = new InsuranceClaim();
        claim.setBillId(dto.getBillId());
        claim.setPatientId(bill.getPatientId());
        claim.setClaimNumber("IC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        claim.setClaimAmount(dto.getClaimAmount());
        claim.setClaimMaterials(dto.getMaterials());
        claim.setStatus("SUBMITTED");
        claim.setSubmitTime(LocalDateTime.now());
        claim.setCreateTime(LocalDateTime.now());
        claim.setUpdateTime(LocalDateTime.now());
        insuranceClaimMapper.insert(claim);

        bill.setStatus("INSURANCE");
        billMapper.updateById(bill);

        return claim;
    }

    @Override
    public InsuranceClaim getById(Long claimId) {
        InsuranceClaim claim = insuranceClaimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("索赔记录不存在");
        }
        return claim;
    }

    @Override
    @Transactional
    public void callback(Long claimId, String status, BigDecimal amount, String remark) {
        InsuranceClaim claim = insuranceClaimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("索赔记录不存在");
        }
        claim.setStatus(status);
        claim.setResponseTime(LocalDateTime.now());
        claim.setRemark(remark);
        claim.setUpdateTime(LocalDateTime.now());
        insuranceClaimMapper.updateById(claim);

        if ("RECEIVED".equals(status)) {
            Bill bill = billMapper.selectById(claim.getBillId());
            if (bill != null) {
                bill.setInsuranceAmount(amount != null ? amount : claim.getClaimAmount());
                bill.setSelfPayAmount(bill.getTotalAmount().subtract(bill.getInsuranceAmount()));
                bill.setStatus("PAID");
                bill.setPayTime(LocalDateTime.now());
                billMapper.updateById(bill);
            }
        }
    }
}
