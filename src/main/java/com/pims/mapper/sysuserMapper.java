package com.pims.mapper;

import com.pims.entity.sysuser;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface sysuserMapper {
    sysuser selectUser(@Param("username")String username, @Param("password")String password);
}
