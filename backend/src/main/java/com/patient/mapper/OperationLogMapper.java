package com.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.patient.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
