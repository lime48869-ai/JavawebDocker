package com.agritrace.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {

    private Long id;
    private String username;
    private String realName;
    private String role;
    private String roleName;
    private String phone;
    private String orgName;
    private String avatar;
    private Integer status;
    private LocalDateTime createdAt;
}
