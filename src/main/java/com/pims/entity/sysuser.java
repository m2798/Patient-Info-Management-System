package com.pims.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class sysuser {
    /** 主键ID */
    private Long id;
    /** 登录账号 */
    private String userName;
    /** 加密密码 */
    private String password;
    /** 真实姓名 */
    private String realName;
    /** 角色：1管理员 2前台 3医生 4药房 5财务 */
    private Integer roleType;
    /** 所属科室ID */
    private Long deptId;
    /** 手机号 */
    private String phone;
    /** 账号状态：0禁用 1启用 */
    private Integer status;
    /** 逻辑删除：0未删 1已删 */
    private Integer isDel;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;

}
