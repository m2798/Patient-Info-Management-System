package com.patient.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.common.BusinessException;
import com.patient.dto.PatientDTO;
import com.patient.entity.PatientInfo;
import com.patient.mapper.PatientInfoMapper;
import com.patient.service.PatientService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class PatientServiceImpl implements PatientService {

    @Resource
    private PatientInfoMapper patientInfoMapper;

    @Override
    public PatientInfo create(PatientDTO dto) {
        PatientInfo exist = patientInfoMapper.selectOne(
                new LambdaQueryWrapper<PatientInfo>().eq(PatientInfo::getIdCard, dto.getIdCard()));
        if (exist != null) {
            throw new BusinessException("该身份证号已存在");
        }
        PatientInfo patient = new PatientInfo();
        patient.setPatientId(generatePatientId());
        patient.setName(dto.getName());
        patient.setGender(dto.getGender());
        patient.setBirthDate(dto.getBirthDate());
        patient.setIdCard(dto.getIdCard());
        patient.setPhone(dto.getPhone());
        patient.setAddress(dto.getAddress());
        patient.setEmergencyContact(dto.getEmergencyContact());
        patient.setEmergencyPhone(dto.getEmergencyPhone());
        patient.setMedicalHistory(dto.getMedicalHistory());
        patient.setStatus("OUTPATIENT");
        patient.setCreateTime(LocalDateTime.now());
        patient.setUpdateTime(LocalDateTime.now());
        patientInfoMapper.insert(patient);
        return patient;
    }

    @Override
    public PatientInfo update(String patientId, PatientDTO dto) {
        PatientInfo patient = patientInfoMapper.selectById(patientId);
        if (patient == null) {
            throw new BusinessException("患者不存在");
        }
        if (StringUtils.hasText(dto.getName())) patient.setName(dto.getName());
        if (StringUtils.hasText(dto.getGender())) patient.setGender(dto.getGender());
        if (dto.getBirthDate() != null) patient.setBirthDate(dto.getBirthDate());
        if (StringUtils.hasText(dto.getPhone())) patient.setPhone(dto.getPhone());
        if (StringUtils.hasText(dto.getAddress())) patient.setAddress(dto.getAddress());
        if (StringUtils.hasText(dto.getEmergencyContact())) patient.setEmergencyContact(dto.getEmergencyContact());
        if (StringUtils.hasText(dto.getEmergencyPhone())) patient.setEmergencyPhone(dto.getEmergencyPhone());
        if (dto.getMedicalHistory() != null) patient.setMedicalHistory(dto.getMedicalHistory());
        if (StringUtils.hasText(dto.getStatus())) patient.setStatus(dto.getStatus());
        patient.setUpdateTime(LocalDateTime.now());
        patientInfoMapper.updateById(patient);
        return patient;
    }

    @Override
    public PatientInfo getById(String patientId) {
        PatientInfo patient = patientInfoMapper.selectById(patientId);
        if (patient == null) {
            throw new BusinessException("患者不存在");
        }
        return patient;
    }

    @Override
    public Page<PatientInfo> list(int page, int size, String name, String status) {
        LambdaQueryWrapper<PatientInfo> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.like(PatientInfo::getName, name);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(PatientInfo::getStatus, status);
        }
        wrapper.orderByDesc(PatientInfo::getCreateTime);
        return patientInfoMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void delete(String patientId) {
        PatientInfo patient = patientInfoMapper.selectById(patientId);
        if (patient == null) {
            throw new BusinessException("患者不存在");
        }
        patientInfoMapper.deleteById(patientId);
    }

    @Override
    public String generatePatientId() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String maxId = patientInfoMapper.selectList(
                new LambdaQueryWrapper<PatientInfo>()
                        .likeRight(PatientInfo::getPatientId, "P" + date)
                        .orderByDesc(PatientInfo::getPatientId)
                        .last("LIMIT 1"))
                .stream().map(PatientInfo::getPatientId).findFirst().orElse("P" + date + "000");
        int seq = Integer.parseInt(maxId.substring(9)) + 1;
        return "P" + date + String.format("%03d", seq);
    }
}
