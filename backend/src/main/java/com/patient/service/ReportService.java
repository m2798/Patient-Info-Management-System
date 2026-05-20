package com.patient.service;

import java.time.LocalDate;
import java.util.Map;

public interface ReportService {
    Map<String, Object> admissionReport(LocalDate startDate, LocalDate endDate);
    Map<String, Object> inventoryReport(String category);
    Map<String, Object> financeReport(LocalDate startDate, LocalDate endDate);
    Map<String, Object> visitReport(LocalDate startDate, LocalDate endDate);
}
