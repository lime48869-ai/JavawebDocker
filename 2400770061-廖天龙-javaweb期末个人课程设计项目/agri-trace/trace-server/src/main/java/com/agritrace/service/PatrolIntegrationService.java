package com.agritrace.service;

import com.agritrace.common.BatchStatus;
import com.agritrace.config.CacheService;
import com.agritrace.dto.PatrolInspectionDTO;
import com.agritrace.entity.TraceBatch;
import com.agritrace.entity.TraceRecord;
import com.agritrace.exception.BusinessException;
import com.agritrace.mapper.TraceBatchMapper;
import com.agritrace.mapper.TraceRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 接收巡检平台推送的巡检结果，作为批次的「巡检」环节追加到履历时间线。
 * 只写环节流水，不生成 inspection_report——质检合格报告属于监管员权限，
 * 不能由外部系统推送的数据代替，否则会绕过「推进质检环节需合格报告」的控制。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PatrolIntegrationService {

    private static final String CACHE_PREFIX = "trace:code:";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TraceBatchMapper batchMapper;
    private final TraceRecordMapper recordMapper;
    private final CacheService cacheService;

    @Transactional(rollbackFor = Exception.class)
    public void appendInspection(PatrolInspectionDTO dto) {
        String code = dto.getTraceCode().trim().toUpperCase();
        TraceBatch batch = batchMapper.selectByTraceCode(code);
        if (batch == null) {
            throw BusinessException.notFound("溯源码不存在：" + code);
        }

        TraceRecord record = new TraceRecord();
        record.setBatchId(batch.getId());
        record.setStageType("PATROL");
        // 标题直接用巡检平台给的检测项目，避免「智能巡检：智能巡检（已完成）」这类重复前缀
        record.setTitle(truncate(dto.getInspectItem(), 100));
        record.setContent(buildContent(dto));
        // 外部系统没有平台账号，操作人记为批次所属生产者，便于追溯"这条记录来自谁的数据"
        record.setOperatorId(batch.getProducerId());
        record.setRecordTime(parseTime(dto.getInspectDate()));
        recordMapper.insert(record);

        cacheService.evict(CACHE_PREFIX + code);
        log.info("接收巡检结果: code={}, result={}, batch={}, recalled={}",
                code, dto.getResult(), batch.getBatchNo(),
                BatchStatus.RECALLED.equals(batch.getStatus()));
    }

    private String buildContent(PatrolInspectionDTO dto) {
        StringBuilder sb = new StringBuilder();
        sb.append("巡检结论：").append("PASS".equals(dto.getResult()) ? "通过" : "发现高风险问题");
        if (dto.getRemark() != null && !dto.getRemark().isBlank()) {
            sb.append("；").append(dto.getRemark());
        }
        sb.append("（由智能巡检平台自动推送）");
        return sb.toString();
    }

    private static String truncate(String value, int max) {
        if (value == null) {
            return "智能巡检结果";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private LocalDateTime parseTime(String value) {        if (value == null || value.isBlank()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(value, TIME);
        } catch (DateTimeParseException e) {
            return LocalDateTime.now();
        }
    }
}
