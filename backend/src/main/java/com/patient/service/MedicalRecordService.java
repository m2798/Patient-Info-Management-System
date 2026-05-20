package com.patient.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.dto.MedicalRecordDTO;
import com.patient.entity.MedicalRecord;

public interface MedicalRecordService {
    MedicalRecord create(MedicalRecordDTO dto, String doctorId);
    MedicalRecord update(Long recordId, MedicalRecordDTO dto, String doctorId);
    MedicalRecord getById(Long recordId);
    Page<MedicalRecord> getByPatientId(String patientId, int page, int size);
    void delete(Long recordId);
}
