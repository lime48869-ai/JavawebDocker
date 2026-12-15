package com.agritrace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 巡检平台推送的巡检结果
 */
@Data
public class PatrolInspectionDTO {

    @NotBlank(message = "traceCode 不能为空")
    @Size(max = 40, message = "溯源码过长")
    private String traceCode;

    @NotBlank(message = "inspectItem 不能为空")
    @Size(max = 200, message = "检测项目过长")
    private String inspectItem;

    @NotBlank(message = "result 不能为空")
    @Pattern(regexp = "^(PASS|FAIL)$", message = "result 只能是 PASS/FAIL")
    private String result;

    /** 巡检时间，格式 yyyy-MM-dd HH:mm:ss；为空取当前时间 */
    private String inspectDate;

    @Size(max = 500, message = "备注过长")
    private String remark;
}
