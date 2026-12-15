package com.agritrace.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BaseDTO {

    private Long id;

    @NotBlank(message = "基地名称不能为空")
    @Size(max = 100, message = "基地名称过长")
    private String baseName;

    @NotBlank(message = "基地位置不能为空")
    private String location;

    @DecimalMin(value = "0", message = "面积不能为负数")
    private BigDecimal area;

    /** 管理员可为他人创建基地；不传则默认为当前用户 */
    private Long managerId;

    private String description;
}
