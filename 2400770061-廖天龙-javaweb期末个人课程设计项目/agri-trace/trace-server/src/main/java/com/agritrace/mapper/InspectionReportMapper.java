package com.agritrace.mapper;

import com.agritrace.entity.InspectionReport;
import com.agritrace.vo.InspectionVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface InspectionReportMapper extends BaseMapper<InspectionReport> {

    List<InspectionVO> selectByBatchId(@Param("batchId") Long batchId);

    /** 是否存在合格报告（推进质检环节的前置校验） */
    int countPassByBatchId(@Param("batchId") Long batchId);

    long countAll();
}
