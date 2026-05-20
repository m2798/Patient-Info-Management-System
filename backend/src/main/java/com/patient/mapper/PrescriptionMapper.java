package com.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.patient.entity.Prescription;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PrescriptionMapper extends BaseMapper<Prescription> {
}
