package com.agritrace.mapper;

import com.agritrace.entity.TraceRecord;
import com.agritrace.vo.RecordVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TraceRecordMapper extends BaseMapper<TraceRecord> {

    List<RecordVO> selectByBatchId(@Param("batchId") Long batchId);

    long countByBatchId(@Param("batchId") Long batchId);
}
