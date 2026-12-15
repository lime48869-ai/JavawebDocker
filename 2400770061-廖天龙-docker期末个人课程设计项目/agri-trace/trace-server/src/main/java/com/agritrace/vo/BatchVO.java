package com.agritrace.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 批次列表项（多表关联结果）
 */
@Data
public class BatchVO {

    private Long id;
    private String batchNo;
    private String traceCode;
    private Long productId;
    private String productName;
    private String categoryName;
    private String coverUrl;
    private Long baseId;
    private String baseName;
    private Long producerId;
    private String producerOrg;
    private java.time.LocalDate produceDate;
    private java.math.BigDecimal quantity;
    private String unit;
    private String currentStage;
    private String currentStageName;
    private String status;
    private String statusName;
    private LocalDateTime createdAt;
}
