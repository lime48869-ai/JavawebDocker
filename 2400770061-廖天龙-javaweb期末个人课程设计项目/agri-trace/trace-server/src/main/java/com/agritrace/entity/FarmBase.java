package com.agritrace.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 种植基地
 */
@Data
public class FarmBase {

    private Long id;
    private String baseName;
    private String location;
    private BigDecimal area;
    private Long managerId;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
