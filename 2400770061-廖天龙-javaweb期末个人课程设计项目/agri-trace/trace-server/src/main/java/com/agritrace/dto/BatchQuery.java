package com.agritrace.dto;

import com.agritrace.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class BatchQuery extends PageQuery {

    /** 批次号 / 溯源码 / 产品名 模糊匹配 */
    private String keyword;
    private String stage;
    private String status;
    private Long productId;
    /** 仅查询本企业批次（数据权限） */
    private Boolean onlyMine;
}
