package com.agritrace.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 环节流水
 */
@Data
public class TraceRecord {

    private Long id;
    private Long batchId;
    private String stageType;
    private String title;
    private String content;
    private Long operatorId;
    private LocalDateTime recordTime;
    /** 多图地址，逗号分隔 */
    private String imageUrls;
    private String location;
    private LocalDateTime createdAt;
}
