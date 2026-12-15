package com.agritrace.mapper;

import com.agritrace.entity.Logistics;
import com.agritrace.vo.LogisticsVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface LogisticsMapper extends BaseMapper<Logistics> {

    List<LogisticsVO> selectByBatchId(@Param("batchId") Long batchId);

    Logistics selectLatestByBatchId(@Param("batchId") Long batchId);

    long countByBatchId(@Param("batchId") Long batchId);
}
