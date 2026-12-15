package com.agritrace.dto;

import com.agritrace.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserQuery extends PageQuery {

    /** 用户名/姓名/机构 模糊匹配 */
    private String keyword;
    private String role;
    private Integer status;
}
