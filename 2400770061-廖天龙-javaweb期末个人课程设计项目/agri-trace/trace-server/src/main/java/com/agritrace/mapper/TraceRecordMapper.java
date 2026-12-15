package com.agritrace.mapper;

import com.agritrace.entity.TraceRecord;
import com.agritrace.vo.RecordVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TraceRecordMapper {

    int insert(TraceRecord record);

    List<RecordVO> selectByBatchId(@Param("batchId") Long batchId);

    long countByBatchId(@Param("batchId") Long batchId);
}
