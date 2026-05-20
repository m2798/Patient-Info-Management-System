package com.patient.service;

import com.patient.dto.ChangePasswordDTO;
import com.patient.dto.LoginDTO;
import com.patient.dto.LoginResultDTO;

public interface AuthService {
    LoginResultDTO login(LoginDTO loginDTO, String ip);
    void logout(String userId);
    void changePassword(String userId, ChangePasswordDTO dto);
}
