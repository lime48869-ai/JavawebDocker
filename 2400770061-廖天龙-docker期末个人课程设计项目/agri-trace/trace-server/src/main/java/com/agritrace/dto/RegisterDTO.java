package com.agritrace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度需在 4-20 位之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度需在 6-32 位之间")
    private String password;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    /**
     * 公开注册只允许普通消费者账号。
     * 农户 / 企业 / 监管员属于经营或监管身份，必须由管理员在后台授予，
     * 不能再由注册请求自行声明，否则任何人都能自封监管员并执行召回。
     */
    @Pattern(regexp = "^$|^CONSUMER$",
            message = "公开注册仅支持普通消费者账号，经营与监管账号请联系管理员授予")
    private String role;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private String orgName;
}
