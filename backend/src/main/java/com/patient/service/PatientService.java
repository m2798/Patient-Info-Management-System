package com.patient.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.dto.PatientDTO;
import com.patient.entity.PatientInfo;

public interface PatientService {
    PatientInfo create(PatientDTO dto);
    PatientInfo update(String patientId, PatientDTO dto);
    PatientInfo getById(String patientId);
    Page<PatientInfo> list(int page, int size, String name, String status);
    void delete(String patientId);
    String generatePatientId();
}
