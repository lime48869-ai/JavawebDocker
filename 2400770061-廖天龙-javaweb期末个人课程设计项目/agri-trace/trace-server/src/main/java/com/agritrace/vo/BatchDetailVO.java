package com.agritrace.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 批次详情：产品 + 基地 + 环节流水 + 质检 + 物流
 */
@Data
public class BatchDetailVO {

    private Long id;
    private String batchNo;
    private String traceCode;
    private Long productId;
    private String productName;
    private String spec;
    private String categoryName;
    private String coverUrl;
    private String description;
    private Long baseId;
    private String baseName;
    private String baseLocation;
    private Long producerId;
    private String producerName;
    private String producerOrg;
    private java.time.LocalDate produceDate;
    private java.math.BigDecimal quantity;
    private String unit;
    private String currentStage;
    private String currentStageName;
    private String nextStage;
    private String nextStageName;
    private String status;
    private String statusName;
    private String remark;
    private java.time.LocalDateTime createdAt;

    private List<RecordVO> records = new ArrayList<>();
    private List<InspectionVO> inspections = new ArrayList<>();
    private List<LogisticsVO> logistics = new ArrayList<>();
}
