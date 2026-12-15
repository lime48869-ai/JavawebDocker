package com.agritrace.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据看板
 */
@Data
public class DashboardVO {

    private long totalBatches;
    private long activeBatches;
    private long finishedBatches;
    private long recalledBatches;
    private long totalProducts;
    private long totalBases;
    private long totalUsers;
    private long totalQueries;
    private long todayQueries;

    private List<StageStatVO> stageStats = new ArrayList<>();
    private List<BatchVO> recentBatches = new ArrayList<>();
    /** 近 7 日新增批次与查询趋势 */
    private List<TrendVO> trends = new ArrayList<>();
}
