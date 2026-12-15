package com.agritrace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductDTO {

    private Long id;

    @NotNull(message = "请选择品类")
    private Long categoryId;

    @NotBlank(message = "产品名称不能为空")
    private String productName;

    private String spec;
    private String unit;

    /** 管理员可代建；企业默认取当前登录用户 */
    private Long producerId;

    private Long baseId;
    private String description;
    private String coverUrl;
    /** 0 上架 1 下架 */
    private Integer status;
}
