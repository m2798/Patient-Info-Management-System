package com.pims.service;


import com.pims.entity.sysuser;
import com.pims.mapper.sysuserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class loginserviceImpl implements loginservice{
    @Resource
    private sysuserMapper sysusermapper;

    @Override
    public String loginverify(String username,String password,Integer role) {
        sysuser sysuser=sysusermapper.selectUser(username,password);
        if(sysuser !=null){
            switch (role){
                case 1: return "admin";          //管理员
                case 2: return "Receptionist";   //前台
                case 3: return "Doctor";         //医生
                case 4: return "Pharmacis";      //药房
                case 5: return "Finance";        //财务
                default: return null;
            }
        }
        return null;
    }
}
