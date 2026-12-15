package com.agritrace.common;

import lombok.Getter;

import java.util.Arrays;

/**
 * 角色枚举
 */
@Getter
public enum RoleEnum {

    FARMER("农户/合作社"),
    ENTERPRISE("加工企业"),
    REGULATOR("监管员"),
    CONSUMER("消费者"),
    ADMIN("系统管理员");

    private final String label;

    RoleEnum(String label) {
        this.label = label;
    }

    public static String labelOf(String code) {
        return Arrays.stream(values())
                .filter(r -> r.name().equalsIgnoreCase(code))
                .map(RoleEnum::getLabel)
                .findFirst()
                .orElse(code);
    }

    /** 校验角色代码是否合法（用于后台授予接口，避免写入脏角色） */
    public static boolean isValid(String code) {
        return code != null && Arrays.stream(values()).anyMatch(r -> r.name().equals(code));
    }
}
