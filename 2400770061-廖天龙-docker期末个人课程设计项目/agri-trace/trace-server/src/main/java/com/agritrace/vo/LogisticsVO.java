package com.agritrace.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LogisticsVO {

    private Long id;
    private String carrier;
    private String trackingNo;
    private String fromLocation;
    private String toLocation;
    private LocalDateTime shipTime;
    private LocalDateTime receiveTime;
    private String status;
    private String statusName;
}
