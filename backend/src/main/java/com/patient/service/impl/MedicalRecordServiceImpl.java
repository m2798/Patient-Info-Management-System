package com.patient.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.common.BusinessException;
import com.patient.dto.MedicalRecordDTO;
import com.patient.entity.MedicalRecord;
import com.patient.mapper.MedicalRecordMapper;
import com.patient.service.MedicalRecordService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

@Service
public class MedicalRecordServiceImpl implements MedicalRecordService {

    @Resource
    private MedicalRecordMapper medicalRecordMapper;

    @Override
    public MedicalRecord create(MedicalRecordDTO dto, String doctorId) {
        MedicalRecord record = new MedicalRecord();
        record.setPatientId(dto.getPatientId());
        record.setDoctorId(doctorId);
        record.setAppointmentId(dto.getAppointmentId());
        record.setVisitDate(dto.getVisitDate() != null ? dto.getVisitDate() : LocalDateTime.now());
        record.setChiefComplaint(dto.getChiefComplaint());
        record.setDiagnosis(dto.getDiagnosis());
        record.setTreatmentPlan(dto.getTreatmentPlan());
        record.setVitalSigns(dto.getVitalSigns());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        medicalRecordMapper.insert(record);
        return record;
    }

    @Override
    public MedicalRecord update(Long recordId, MedicalRecordDTO dto, String doctorId) {
        MedicalRecord record = medicalRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("医疗记录不存在");
        }
        record.setChiefComplaint(dto.getChiefComplaint());
        record.setDiagnosis(dto.getDiagnosis());
        record.setTreatmentPlan(dto.getTreatmentPlan());
        record.setVitalSigns(dto.getVitalSigns());
        record.setUpdateTime(LocalDateTime.now());
        medicalRecordMapper.updateById(record);
        return record;
    }

    @Override
    public MedicalRecord getById(Long recordId) {
        MedicalRecord record = medicalRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("医疗记录不存在");
        }
        return record;
    }

    @Override
    public Page<MedicalRecord> getByPatientId(String patientId, int page, int size) {
        return medicalRecordMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getPatientId, patientId)
                        .orderByDesc(MedicalRecord::getVisitDate));
    }

    @Override
    public void delete(Long recordId) {
        MedicalRecord record = medicalRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("医疗记录不存在");
        }
        record.setIsDeleted(true);
        medicalRecordMapper.updateById(record);
    }
}
