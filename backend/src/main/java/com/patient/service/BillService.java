package com.patient.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.dto.BillSettleDTO;
import com.patient.entity.Bill;

import java.math.BigDecimal;

public interface BillService {
    Bill generateBill(String patientId, String userId);
    Bill getByPatientId(String patientId);
    Bill getById(Long billId);
    void settle(Long billId, BillSettleDTO dto, String userId);
    void refund(Long billId, BigDecimal refundAmount, String reason);
    Page<Bill> list(int page, int size, String status);
}
