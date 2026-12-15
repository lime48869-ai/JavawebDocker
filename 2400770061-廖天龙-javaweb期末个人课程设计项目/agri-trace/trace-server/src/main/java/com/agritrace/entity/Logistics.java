package com.agritrace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流记录
 */
@Data
@TableName("logistics")
public class Logistics {

    @TableId(type = IdType.AUTO)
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
