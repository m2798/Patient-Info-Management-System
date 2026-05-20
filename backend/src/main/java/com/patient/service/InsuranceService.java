package com.patient.service;

import com.patient.dto.InsuranceClaimDTO;
import com.patient.entity.InsuranceClaim;

public interface InsuranceService {
    InsuranceClaim submit(InsuranceClaimDTO dto, String userId);
    InsuranceClaim getById(Long claimId);
    void callback(Long claimId, String status, java.math.BigDecimal amount, String remark);
}
