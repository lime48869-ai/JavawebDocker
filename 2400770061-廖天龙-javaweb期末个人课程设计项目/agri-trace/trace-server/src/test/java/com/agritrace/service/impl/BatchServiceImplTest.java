package com.agritrace.service.impl;

import com.agritrace.common.BatchStage;
import com.agritrace.common.BatchStatus;
import com.agritrace.common.UserContext;
import com.agritrace.config.CacheService;
import com.agritrace.dto.AdvanceDTO;
import com.agritrace.dto.InspectionDTO;
import com.agritrace.entity.TraceBatch;
import com.agritrace.exception.BusinessException;
import com.agritrace.mapper.*;
import com.agritrace.utils.TraceCodeUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("批次状态机、质检前置校验与不合格自动召回测试")
class BatchServiceImplTest {

    @Mock private TraceBatchMapper batchMapper;
    @Mock private TraceRecordMapper recordMapper;
    @Mock private InspectionReportMapper inspectionMapper;
    @Mock private LogisticsMapper logisticsMapper;
    @Mock private ProductMapper productMapper;
    @Mock private FarmBaseMapper baseMapper;
    @Mock private TraceCodeUtils traceCodeUtils;
    @Mock private CacheService cacheService;

    @InjectMocks
    private BatchServiceImpl service;

    @BeforeEach
    void setUp() {
        UserContext.set(new UserContext.LoginUser(1L, "admin", "平台管理员", "ADMIN"));
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    @DisplayName("已召回批次冻结流转，推进返回 409")
    void recalledBatchCannotAdvance() {
        TraceBatch batch = new TraceBatch();
        batch.setId(5L);
        batch.setStatus(BatchStatus.RECALLED);
        batch.setCurrentStage(BatchStage.PROCESSED.getCode());
        when(batchMapper.selectById(5L)).thenReturn(batch);

        AdvanceDTO dto = new AdvanceDTO();
        dto.setTitle("尝试推进");
        BusinessException ex = assertThrows(BusinessException.class, () -> service.advance(5L, dto));
        assertEquals(409, ex.getCode());
    }

    @Test
    @DisplayName("推进到质检环节前必须存在合格报告")
    void advanceToInspectedRequiresPassReport() {
        TraceBatch batch = new TraceBatch();
        batch.setId(4L);
        batch.setStatus(BatchStatus.ACTIVE);
        batch.setCurrentStage(BatchStage.PROCESSED.getCode());
        batch.setProducerId(4L);
        when(batchMapper.selectById(4L)).thenReturn(batch);
        when(inspectionMapper.countPassByBatchId(4L)).thenReturn(0);

        AdvanceDTO dto = new AdvanceDTO();
        dto.setTitle("质检推进");
        BusinessException ex = assertThrows(BusinessException.class, () -> service.advance(4L, dto));
        assertEquals(409, ex.getCode());
        verify(batchMapper, never()).updateStage(anyLong(), any(), any(), any());
    }

    @Test
    @DisplayName("推进到物流环节前必须先登记物流信息")
    void advanceToShippedRequiresLogistics() {
        TraceBatch batch = new TraceBatch();
        batch.setId(9L);
        batch.setStatus(BatchStatus.ACTIVE);
        batch.setCurrentStage(BatchStage.STORED.getCode());
        when(batchMapper.selectById(9L)).thenReturn(batch);
        when(logisticsMapper.countByBatchId(9L)).thenReturn(0L);

        AdvanceDTO dto = new AdvanceDTO();
        dto.setTitle("发运");
        BusinessException ex = assertThrows(BusinessException.class, () -> service.advance(9L, dto));
        assertEquals(409, ex.getCode());
    }

    @Test
    @DisplayName("质检判定 FAIL 时自动触发召回并失效缓存")
    void failInspectionAutoRecallsBatch() {
        TraceBatch batch = new TraceBatch();
        batch.setId(4L);
        batch.setBatchNo("BT20261005-012");
        batch.setTraceCode("GZ202610050000122");
        batch.setStatus(BatchStatus.ACTIVE);
        batch.setCurrentStage(BatchStage.PROCESSED.getCode());
        when(batchMapper.selectById(4L)).thenReturn(batch);
        when(batchMapper.recall(4L)).thenReturn(1);

        InspectionDTO dto = new InspectionDTO();
        dto.setInspectItem("农残抽检");
        dto.setResult("FAIL");
        dto.setInspectDate(LocalDate.now());
        dto.setRemark("检出超标");

        service.addInspection(4L, dto);

        verify(inspectionMapper).insert(any());
        verify(batchMapper).recall(4L);
        verify(recordMapper).insert(argThat(r -> "RECALLED".equals(r.getStageType())));
        verify(cacheService).evict("trace:code:GZ202610050000122");
    }
}
