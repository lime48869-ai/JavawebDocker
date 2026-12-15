package com.agritrace.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BatchCreateDTO {

    @NotNull(message = "请选择产品")
    private Long productId;

    private Long baseId;

    @NotNull(message = "请选择生产日期")
    private LocalDate produceDate;

    @NotNull(message = "请填写数量")
    @DecimalMin(value = "0.01", message = "数量必须大于 0")
    private BigDecimal quantity;

    private String unit;
    private String remark;
}
