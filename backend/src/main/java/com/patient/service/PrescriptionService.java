package com.patient.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.dto.PrescriptionDTO;
import com.patient.entity.Prescription;

public interface PrescriptionService {
    Prescription create(PrescriptionDTO dto, String doctorId);
    void check(Long prescId, String status, String userId);
    Prescription getDetail(Long prescId);
    Page<Prescription> getByPatientId(String patientId, int page, int size);
}
