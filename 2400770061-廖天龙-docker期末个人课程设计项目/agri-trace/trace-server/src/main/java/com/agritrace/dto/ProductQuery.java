package com.agritrace.dto;

import com.agritrace.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductQuery extends PageQuery {

    private String keyword;
    private Long categoryId;
    private Integer status;
    /** 仅查询当前企业自己的产品（数据权限） */
    private Boolean onlyMine;
}
