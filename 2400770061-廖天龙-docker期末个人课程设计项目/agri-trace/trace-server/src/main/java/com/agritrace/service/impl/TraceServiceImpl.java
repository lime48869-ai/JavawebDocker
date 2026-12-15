package com.agritrace.service.impl;

import com.agritrace.common.BatchStatus;
import com.agritrace.config.CacheService;
import com.agritrace.entity.ConsumerQueryLog;
import com.agritrace.exception.BusinessException;
import com.agritrace.mapper.ConsumerQueryLogMapper;
import com.agritrace.mapper.LogisticsMapper;
import com.agritrace.mapper.TraceBatchMapper;
import com.agritrace.mapper.InspectionReportMapper;
import com.agritrace.mapper.TraceRecordMapper;
import com.agritrace.service.TraceService;
import com.agritrace.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 公开溯源：免登录查询，结果写入 Redis 缓存（默认 5 分钟），
 * 批次流转 / 质检 / 召回时主动失效缓存。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TraceServiceImpl implements TraceService {

    private static final String CACHE_PREFIX = "trace:code:";

    private final TraceBatchMapper batchMapper;
    private final TraceRecordMapper recordMapper;
    private final InspectionReportMapper inspectionMapper;
    private final LogisticsMapper logisticsMapper;
    private final ConsumerQueryLogMapper queryLogMapper;
    private final CacheService cacheService;

    @Value("${agri.cache.trace-ttl-seconds:300}")
    private long ttlSeconds;

    @Override
    public TraceVO query(String traceCode, String ip) {
        if (traceCode == null || traceCode.isBlank()) {
            throw BusinessException.badRequest("请输入溯源码");
        }
        String code = traceCode.trim().toUpperCase();
        String cacheKey = CACHE_PREFIX + code;

        TraceVO cached = cacheService.get(cacheKey, TraceVO.class);
        if (cached == null) {
            cached = loadFromDb(code);
            cacheService.put(cacheKey, cached, ttlSeconds);
        }

        // 查询日志与次数每次都实时更新，不受缓存影响；构造独立副本避免原地修改进程内缓存对象
        ConsumerQueryLog queryLog = new ConsumerQueryLog();
        queryLog.setTraceCode(code);
        queryLog.setQueryIp(ip);
        queryLog.setQueryTime(LocalDateTime.now());
        queryLogMapper.insert(queryLog);

        TraceVO vo = copyOf(cached);
        vo.setQueryCount(queryLogMapper.countByCode(code));

        log.info("溯源查询: code={}, ip={}", code, ip);
        return vo;
    }

    private TraceVO copyOf(TraceVO src) {
        TraceVO copy = new TraceVO();
        copy.setTraceCode(src.getTraceCode());
        copy.setBatchNo(src.getBatchNo());
        copy.setProductName(src.getProductName());
        copy.setSpec(src.getSpec());
        copy.setCategoryName(src.getCategoryName());
        copy.setCoverUrl(src.getCoverUrl());
        copy.setDescription(src.getDescription());
        copy.setBaseName(src.getBaseName());
        copy.setBaseLocation(src.getBaseLocation());
        copy.setProducerOrg(src.getProducerOrg());
        copy.setProduceDate(src.getProduceDate());
        copy.setQuantity(src.getQuantity());
        copy.setUnit(src.getUnit());
        copy.setCurrentStage(src.getCurrentStage());
        copy.setCurrentStageName(src.getCurrentStageName());
        copy.setStatus(src.getStatus());
        copy.setStatusName(src.getStatusName());
        copy.setRemark(src.getRemark());
        copy.setRecords(src.getRecords());
        copy.setInspections(src.getInspections());
        copy.setLogistics(src.getLogistics());
        return copy;
    }

    @Override
    public List<BatchVO> hot(int limit) {
        List<BatchVO> list = batchMapper.selectRecent(Math.max(1, Math.min(limit, 20)));
        list.forEach(vo -> {
            vo.setCurrentStageName(BatchServiceImpl.stageName(vo.getCurrentStage()));
            vo.setStatusName(BatchStatus.labelOf(vo.getStatus()));
        });
        return list;
    }

    @Override
    public void ensureExists(String traceCode) {
        String code = traceCode == null ? "" : traceCode.trim().toUpperCase();
        if (code.isEmpty() || batchMapper.selectByTraceCode(code) == null) {
            throw BusinessException.notFound("溯源码不存在，请核对后重试");
        }
    }

    private TraceVO loadFromDb(String code) {
        BatchDetailVO detail = batchMapper.selectDetailByCode(code);
        if (detail == null) {
            throw BusinessException.notFound("溯源码不存在，请核对后重试");
        }

        TraceVO vo = new TraceVO();
        vo.setTraceCode(detail.getTraceCode());
        vo.setBatchNo(detail.getBatchNo());
        vo.setProductName(detail.getProductName());
        vo.setSpec(detail.getSpec());
        vo.setCategoryName(detail.getCategoryName());
        vo.setCoverUrl(detail.getCoverUrl());
        vo.setDescription(detail.getDescription());
        vo.setBaseName(detail.getBaseName());
        vo.setBaseLocation(detail.getBaseLocation());
        vo.setProducerOrg(detail.getProducerOrg());
        vo.setProduceDate(detail.getProduceDate());
        vo.setQuantity(detail.getQuantity());
        vo.setUnit(detail.getUnit());
        vo.setCurrentStage(detail.getCurrentStage());
        vo.setCurrentStageName(BatchServiceImpl.stageName(detail.getCurrentStage()));
        vo.setStatus(detail.getStatus());
        vo.setStatusName(BatchStatus.labelOf(detail.getStatus()));
        vo.setRemark(detail.getRemark());

        List<RecordVO> records = recordMapper.selectByBatchId(detail.getId());
        records.forEach(r -> r.setStageName(BatchServiceImpl.stageName(r.getStageType())));
        vo.setRecords(records);

        List<InspectionVO> inspections = inspectionMapper.selectByBatchId(detail.getId());
        inspections.forEach(i -> i.setResultName("PASS".equals(i.getResult()) ? "合格" : "不合格"));
        vo.setInspections(inspections);

        List<LogisticsVO> logistics = logisticsMapper.selectByBatchId(detail.getId());
        logistics.forEach(l -> l.setStatusName("DELIVERED".equals(l.getStatus()) ? "已签收" : "运输中"));
        vo.setLogistics(logistics);
        return vo;
    }
}
