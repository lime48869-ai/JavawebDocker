package com.agritrace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LogisticsDTO {

    @NotBlank(message = "请填写承运商")
    private String carrier;

    @NotBlank(message = "请填写运单号")
    private String trackingNo;

    @NotBlank(message = "请填写起运地")
    private String fromLocation;

    @NotBlank(message = "请填写目的地")
    private String toLocation;

    private LocalDateTime shipTime;
    private LocalDateTime receiveTime;
    /** SHIPPING / DELIVERED */
    private String status;
}
