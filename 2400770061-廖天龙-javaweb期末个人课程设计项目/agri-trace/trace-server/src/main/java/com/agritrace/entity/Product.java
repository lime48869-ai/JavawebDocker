package com.agritrace.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 产品
 */
@Data
public class Product {

    private Long id;
    private Long categoryId;
    private String productName;
    private String spec;
    private String unit;
    private Long producerId;
    private Long baseId;
    private String description;
    private String coverUrl;
    /** 0 上架 1 下架 */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
