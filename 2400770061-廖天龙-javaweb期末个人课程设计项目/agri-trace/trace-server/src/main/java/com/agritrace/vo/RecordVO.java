package com.agritrace.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RecordVO {

    private Long id;
    private String stageType;
    private String stageName;
    private String title;
    private String content;
    private Long operatorId;
    private String operatorName;
    private LocalDateTime recordTime;
    private String imageUrls;
    private String location;
}
