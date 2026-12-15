package com.agritrace.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 质检报告
 */
@Data
public class InspectionReport {

    private Long id;
    private Long batchId;
    private String inspectItem;
    /** PASS 合格 / FAIL 不合格 */
    private String result;
    private Long inspectorId;
    private LocalDate inspectDate;
    private String reportFile;
    private String remark;
    private LocalDateTime createdAt;
}
