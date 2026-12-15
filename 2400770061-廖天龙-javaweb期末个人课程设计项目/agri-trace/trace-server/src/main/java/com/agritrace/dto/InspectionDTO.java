package com.agritrace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

@Data
public class InspectionDTO {

    @NotBlank(message = "请填写检测项目")
    private String inspectItem;

    @NotBlank(message = "请选择检测结论")
    @Pattern(regexp = "^(PASS|FAIL)$", message = "检测结论只能是 PASS 或 FAIL")
    private String result;

    @NotNull(message = "请选择检测日期")
    private LocalDate inspectDate;

    private String reportFile;
    private String remark;
}
