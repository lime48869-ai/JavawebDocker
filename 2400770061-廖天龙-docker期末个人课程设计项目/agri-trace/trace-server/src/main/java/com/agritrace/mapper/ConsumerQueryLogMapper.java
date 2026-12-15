package com.agritrace.mapper;

import com.agritrace.entity.ConsumerQueryLog;
import org.apache.ibatis.annotations.Param;

public interface ConsumerQueryLogMapper {

    int insert(ConsumerQueryLog log);

    long countAll();

    long countToday();

    long countByCode(@Param("traceCode") String traceCode);

    /** 近 N 天查询趋势 */
    java.util.List<com.agritrace.vo.TrendVO> selectQueryTrend(@Param("days") int days);
}
