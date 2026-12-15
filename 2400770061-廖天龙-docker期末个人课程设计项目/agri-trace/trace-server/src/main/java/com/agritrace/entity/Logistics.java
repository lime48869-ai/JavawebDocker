package com.agritrace.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流记录
 */
@Data
public class Logistics {

    private Long id;
    private Long batchId;
    private String carrier;
    private String trackingNo;
    private String fromLocation;
    private String toLocation;
    private LocalDateTime shipTime;
    private LocalDateTime receiveTime;
    /** SHIPPING 运输中 / DELIVERED 已签收 */
    private String status;
    private LocalDateTime createdAt;
}
