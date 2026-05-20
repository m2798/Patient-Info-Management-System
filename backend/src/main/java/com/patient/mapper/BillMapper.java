package com.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.patient.entity.Bill;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BillMapper extends BaseMapper<Bill> {
}
