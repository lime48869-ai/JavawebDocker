package com.agritrace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 环节流水
 */
@Data
@TableName("trace_record")
public class TraceRecord {

    @TableId(type = IdType.AUTO)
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
