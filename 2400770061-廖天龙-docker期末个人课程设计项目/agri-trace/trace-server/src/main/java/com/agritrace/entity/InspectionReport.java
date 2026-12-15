package com.agritrace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 质检报告
 */
@Data
@TableName("inspection_report")
public class InspectionReport {

    @TableId(type = IdType.AUTO)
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
