package com.agritrace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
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
