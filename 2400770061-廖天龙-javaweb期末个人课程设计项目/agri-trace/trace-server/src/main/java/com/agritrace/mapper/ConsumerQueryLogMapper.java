package com.agritrace.mapper;

import com.agritrace.entity.ConsumerQueryLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface ConsumerQueryLogMapper extends BaseMapper<ConsumerQueryLog> {

    long countAll();

    long countToday();

    long countByCode(@Param("traceCode") String traceCode);

    /** 近 N 天查询趋势 */
    java.util.List<com.agritrace.vo.TrendVO> selectQueryTrend(@Param("days") int days);
}
