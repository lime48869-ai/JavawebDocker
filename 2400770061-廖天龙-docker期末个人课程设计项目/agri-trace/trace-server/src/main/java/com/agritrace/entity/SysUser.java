package com.agritrace.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户
 */
@Data
public class SysUser {

    private Long id;
    private String username;
    /** BCrypt 密文，任何对外 VO 都不得携带 */
    private String passwordHash;
    private String realName;
    /** FARMER/ENTERPRISE/REGULATOR/CONSUMER/ADMIN */
    private String role;
    private String phone;
    private String orgName;
    private String avatar;
    /** 0 正常 1 禁用 */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
