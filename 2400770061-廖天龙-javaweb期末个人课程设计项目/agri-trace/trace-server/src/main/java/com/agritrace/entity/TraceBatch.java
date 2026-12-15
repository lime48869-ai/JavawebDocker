package com.agritrace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 生产批次（核心表）
 */
@Data
@TableName("trace_batch")
public class TraceBatch {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String batchNo;
    private String traceCode;
    private Long productId;
    private Long baseId;
    private Long producerId;
    private LocalDate produceDate;
    private BigDecimal quantity;
    private String unit;
    /** 当前环节：DRAFT/PLANTED/HARVESTED/PROCESSED/INSPECTED/STORED/SHIPPED/SOLD */
    private String currentStage;
    /** 批次状态：DRAFT/ACTIVE/FINISHED/RECALLED */
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
