package com.agritrace.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消费者溯源查询日志
 */
@Data
public class ConsumerQueryLog {

    private Long id;
    private String traceCode;
    private String queryIp;
    private LocalDateTime queryTime;
}
