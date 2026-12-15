package com.agritrace.service;

import com.agritrace.common.PageResult;
import com.agritrace.dto.*;
import com.agritrace.vo.BatchDetailVO;
import com.agritrace.vo.BatchVO;

public interface BatchService {

    PageResult<BatchVO> page(BatchQuery query);

    BatchDetailVO detail(Long id);

    /** 创建批次并生成唯一溯源码 */
    BatchDetailVO create(BatchCreateDTO dto);

    /** 按状态机推进一个环节（事务：写流水 + 更新批次） */
    BatchDetailVO advance(Long id, AdvanceDTO dto);

    /** 监管员召回 */
    void recall(Long id, RecallDTO dto);

    /** 提交质检报告 */
    void addInspection(Long id, InspectionDTO dto);

    /** 登记物流 */
    void addLogistics(Long id, LogisticsDTO dto);

    void delete(Long id);

    /** 导出批次列表 CSV（按当前筛选条件与数据权限） */
    String exportCsv(BatchQuery query);
}
