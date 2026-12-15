package com.agritrace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoryDTO {

    private Long id;

    @NotBlank(message = "品类名称不能为空")
    private String name;

    /** 父级 id，0 或 null 表示根节点 */
    private Long parentId;

    private Integer sort;
    private String icon;
}
