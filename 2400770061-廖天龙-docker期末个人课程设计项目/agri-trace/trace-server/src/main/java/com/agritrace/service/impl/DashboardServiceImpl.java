package com.agritrace.service.impl;

import com.agritrace.common.BatchStage;
import com.agritrace.common.BatchStatus;
import com.agritrace.mapper.*;
import com.agritrace.service.DashboardService;
import com.agritrace.vo.BatchVO;
import com.agritrace.vo.DashboardVO;
import com.agritrace.vo.StageStatVO;
import com.agritrace.vo.TrendVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TraceBatchMapper batchMapper;
    private final ProductMapper productMapper;
    private final FarmBaseMapper baseMapper;
    private final SysUserMapper userMapper;
    private final ConsumerQueryLogMapper queryLogMapper;

    @Override
    public DashboardVO overview() {
        DashboardVO vo = new DashboardVO();
        vo.setTotalBatches(batchMapper.countAll());
        vo.setActiveBatches(batchMapper.countByStatus(BatchStatus.ACTIVE));
        vo.setFinishedBatches(batchMapper.countByStatus(BatchStatus.FINISHED));
        vo.setRecalledBatches(batchMapper.countByStatus(BatchStatus.RECALLED));
        vo.setTotalProducts(productMapper.countAll());
        vo.setTotalBases(baseMapper.countAll());
        vo.setTotalUsers(userMapper.countAll());
        vo.setTotalQueries(queryLogMapper.countAll());
        vo.setTodayQueries(queryLogMapper.countToday());

        // 补齐 8 个环节，缺失的补 0，方便前端画柱状图
        Map<String, Long> counted = batchMapper.countGroupByStage().stream()
                .collect(Collectors.toMap(StageStatVO::getStage, StageStatVO::getCount, (a, b) -> a + b));
        List<StageStatVO> stats = new ArrayList<>();
        for (BatchStage stage : BatchStage.values()) {
            stats.add(new StageStatVO(stage.getCode(), stage.getLabel(),
                    counted.getOrDefault(stage.getCode(), 0L)));
        }
        vo.setStageStats(stats);

        List<BatchVO> recent = batchMapper.selectRecent(5);
        recent.forEach(b -> {
            b.setCurrentStageName(BatchServiceImpl.stageName(b.getCurrentStage()));
            b.setStatusName(BatchStatus.labelOf(b.getStatus()));
        });
        vo.setRecentBatches(recent);
        vo.setTrends(buildTrends());
        return vo;
    }

    /**
     * 近 7 日趋势：新增批次 + 溯源查询，缺失日期补 0
     */
    private List<TrendVO> buildTrends() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        Map<String, long[]> map = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            map.put(LocalDate.now().minusDays(i).format(fmt), new long[]{0L, 0L});
        }
        batchMapper.selectBatchTrend(7).forEach(t -> {
            long[] v = map.get(t.getDate());
            if (v != null) {
                v[0] = t.getBatches();
            }
        });
        queryLogMapper.selectQueryTrend(7).forEach(t -> {
            long[] v = map.get(t.getDate());
            if (v != null) {
                v[1] = t.getQueries();
            }
        });
        List<TrendVO> trends = new ArrayList<>();
        map.forEach((date, v) -> {
            TrendVO tv = new TrendVO();
            tv.setDate(date);
            tv.setBatches(v[0]);
            tv.setQueries(v[1]);
            trends.add(tv);
        });
        return trends;
    }
}
