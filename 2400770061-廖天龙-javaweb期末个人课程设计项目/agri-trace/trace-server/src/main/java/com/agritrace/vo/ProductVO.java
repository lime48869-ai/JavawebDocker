package com.agritrace.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProductVO {

    private Long id;
    private Long categoryId;
    private String categoryName;
    private String productName;
    private String spec;
    private String unit;
    private Long producerId;
    private String producerName;
    private String producerOrg;
    private Long baseId;
    private String baseName;
    private String description;
    private String coverUrl;
    private Integer status;
    private LocalDateTime createdAt;
}
