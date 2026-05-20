package com.patient.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.patient.entity.*;
import com.patient.mapper.*;
import com.patient.service.ReportService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    @Resource
    private PatientInfoMapper patientInfoMapper;
    @Resource
    private DrugInventoryMapper drugInventoryMapper;
    @Resource
    private BillMapper billMapper;
    @Resource
    private MedicalRecordMapper medicalRecordMapper;
    @Resource
    private AppointmentMapper appointmentMapper;

    @Override
    public Map<String, Object> admissionReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDateTime.now().minusDays(30).toLocalDate().atStartOfDay();
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();

        List<PatientInfo> admitted = patientInfoMapper.selectList(
                new LambdaQueryWrapper<PatientInfo>()
                        .eq(PatientInfo::getStatus, "HOSPITALIZED")
                        .between(PatientInfo::getCreateTime, start, end));
        List<PatientInfo> discharged = patientInfoMapper.selectList(
                new LambdaQueryWrapper<PatientInfo>()
                        .eq(PatientInfo::getStatus, "DISCHARGED")
                        .between(PatientInfo::getUpdateTime, start, end));

        Map<String, Object> result = new HashMap<>();
        result.put("admissionCount", admitted.size());
        result.put("dischargeCount", discharged.size());
        result.put("hospitalizedCount", patientInfoMapper.selectCount(
                new LambdaQueryWrapper<PatientInfo>().eq(PatientInfo::getStatus, "HOSPITALIZED")));
        result.put("period", startDate + " ~ " + endDate);
        return result;
    }

    @Override
    public Map<String, Object> inventoryReport(String category) {
        List<DrugInventory> drugs;
        if (category != null && !category.isEmpty()) {
            drugs = drugInventoryMapper.selectList(
                    new LambdaQueryWrapper<DrugInventory>().eq(DrugInventory::getCategory, category));
        } else {
            drugs = drugInventoryMapper.selectList(null);
        }

        int totalStock = drugs.stream().mapToInt(DrugInventory::getStockQty).sum();
        BigDecimal totalValue = drugs.stream()
                .map(d -> d.getUnitPrice().multiply(BigDecimal.valueOf(d.getStockQty())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long alertCount = drugs.stream().filter(d -> d.getStockQty() <= d.getThreshold()).count();

        Map<String, Object> result = new HashMap<>();
        result.put("totalDrugs", drugs.size());
        result.put("totalStock", totalStock);
        result.put("totalStockValue", totalValue);
        result.put("alertCount", alertCount);
        result.put("categoryDistribution", drugs.stream()
                .collect(Collectors.groupingBy(DrugInventory::getCategory, Collectors.counting())));
        return result;
    }

    @Override
    public Map<String, Object> financeReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDateTime.now().minusDays(30).toLocalDate().atStartOfDay();
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();

        List<Bill> bills = billMapper.selectList(
                new LambdaQueryWrapper<Bill>()
                        .between(Bill::getGenerateTime, start, end)
                        .eq(Bill::getStatus, "PAID"));

        BigDecimal totalIncome = bills.stream().map(Bill::getPaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalInsurance = bills.stream().map(Bill::getInsuranceAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalSelfPay = bills.stream().map(Bill::getSelfPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new HashMap<>();
        result.put("totalIncome", totalIncome);
        result.put("insuranceAmount", totalInsurance);
        result.put("selfPayAmount", totalSelfPay);
        result.put("billCount", bills.size());
        result.put("period", startDate + " ~ " + endDate);
        return result;
    }

    @Override
    public Map<String, Object> visitReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDateTime.now().minusDays(30).toLocalDate().atStartOfDay();
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();

        List<MedicalRecord> records = medicalRecordMapper.selectList(
                new LambdaQueryWrapper<MedicalRecord>().between(MedicalRecord::getVisitDate, start, end));

        Map<String, Object> result = new HashMap<>();
        result.put("visitCount", records.size());
        result.put("patientCount", records.stream().map(MedicalRecord::getPatientId).distinct().count());
        result.put("period", startDate + " ~ " + endDate);
        return result;
    }
}
