package com.patient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResultDTO {
    private String userId;
    private String realName;
    private String role;
    private String token;
    private Long expireTime;
}
