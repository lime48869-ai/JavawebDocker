package com.agritrace.vo;

import lombok.Data;

/**
 * 看板趋势项：某日新增批次 / 溯源查询次数
 */
@Data
public class TrendVO {

    private String date;
    private long batches;
    private long queries;
}
