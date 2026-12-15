package com.agritrace.mapper;

import com.agritrace.dto.BatchQuery;
import com.agritrace.entity.TraceBatch;
import com.agritrace.vo.BatchDetailVO;
import com.agritrace.vo.BatchVO;
import com.agritrace.vo.StageStatVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TraceBatchMapper {

    int insert(TraceBatch batch);

    TraceBatch selectById(@Param("id") Long id);

    TraceBatch selectByTraceCode(@Param("traceCode") String traceCode);

    BatchDetailVO selectDetail(@Param("id") Long id);

    BatchDetailVO selectDetailByCode(@Param("traceCode") String traceCode);

    List<BatchVO> selectPage(@Param("q") BatchQuery query,
                             @Param("producerId") Long producerId,
                             @Param("farmerId") Long farmerId);

    long countPage(@Param("q") BatchQuery query,
                   @Param("producerId") Long producerId,
                   @Param("farmerId") Long farmerId);

    /**
     * 条件推进环节：只有当前环节仍等于 expectedStage 时才更新。
     * 返回 0 表示批次已被其他事务推进或召回，调用方必须放弃本次操作，
     * 否则会覆盖召回状态或把同一环节重复推进。
     */
    int updateStage(@Param("id") Long id,
                    @Param("expectedStage") String expectedStage,
                    @Param("stage") String stage,
                    @Param("status") String status);

    /** 条件召回：已召回批次不会被重复置为召回，返回 0 表示状态已变化 */
    int recall(@Param("id") Long id);

    int deleteById(@Param("id") Long id);

    long countByProduct(@Param("productId") Long productId);

    long countByBase(@Param("baseId") Long baseId);

    /** 统计某溯源码前缀的批次数量，用于生成当日序列 */
    int countByCodePrefix(@Param("prefix") String prefix);

    long countAll();

    long countByStatus(@Param("status") String status);

    long countByProducer(@Param("producerId") Long producerId);

    List<StageStatVO> countGroupByStage();

    List<BatchVO> selectRecent(@Param("limit") int limit);

    /** 近 N 天新增批次趋势 */
    List<com.agritrace.vo.TrendVO> selectBatchTrend(@Param("days") int days);

    /** 导出用：不分页，由数据库按 limit 限量，避免全表读入内存 */
    List<BatchVO> selectForExport(@Param("q") BatchQuery query,
                                  @Param("producerId") Long producerId,
                                  @Param("farmerId") Long farmerId,
                                  @Param("limit") int limit);
}
