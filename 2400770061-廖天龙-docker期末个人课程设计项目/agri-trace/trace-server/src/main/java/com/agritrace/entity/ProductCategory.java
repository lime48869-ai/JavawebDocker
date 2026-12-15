package com.agritrace.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 产品品类（parentId = 0 表示根节点）
 */
@Data
public class ProductCategory {

    private Long id;
    private String name;
    private Long parentId;
    private Integer sort;
    private String icon;
    private LocalDateTime createdAt;
}
