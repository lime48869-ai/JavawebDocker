package com.agritrace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消费者溯源查询日志
 */
@Data
@TableName("consumer_query_log")
public class ConsumerQueryLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String traceCode;
    private String queryIp;
    private LocalDateTime queryTime;
}
