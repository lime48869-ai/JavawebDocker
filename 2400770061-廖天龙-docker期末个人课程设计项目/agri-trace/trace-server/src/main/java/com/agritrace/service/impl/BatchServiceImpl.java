package com.agritrace.service.impl;

import com.agritrace.common.*;
import com.agritrace.config.CacheService;
import com.agritrace.dto.*;
import com.agritrace.entity.*;
import com.agritrace.exception.BusinessException;
import com.agritrace.mapper.*;
import com.agritrace.service.BatchService;
import com.agritrace.utils.TraceCodeUtils;
import com.agritrace.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 批次业务：创建（生成溯源码）、状态机推进、质检、物流、召回。
 * 环节推进在一个事务内同时写流水与更新批次，任一失败整体回滚。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchServiceImpl implements BatchService {

    private static final String TRACE_CACHE_PREFIX = "trace:code:";
    /** 单次导出行数上限：由数据库限量，避免把全表读进堆内存再截断 */
    private static final int EXPORT_MAX_ROWS = 5000;

    private final TraceBatchMapper batchMapper;
    private final TraceRecordMapper recordMapper;
    private final InspectionReportMapper inspectionMapper;
    private final LogisticsMapper logisticsMapper;
    private final ProductMapper productMapper;
    private final FarmBaseMapper baseMapper;
    private final TraceCodeUtils traceCodeUtils;
    private final CacheService cacheService;

    // ------------------------------------------------------------------
    // 查询
    // ------------------------------------------------------------------

    @Override
    public PageResult<BatchVO> page(BatchQuery query) {
        Long producerId = null;
        Long farmerId = null;
        if ("ENTERPRISE".equals(UserContext.getRole())) {
            producerId = UserContext.getUserId();
        } else if ("FARMER".equals(UserContext.getRole())) {
            // 农户只看自己负责基地的批次
            farmerId = UserContext.getUserId();
        } else if (Boolean.TRUE.equals(query.getOnlyMine())) {
            producerId = UserContext.getUserId();
        }
        long total = batchMapper.countPage(query, producerId, farmerId);
        List<BatchVO> list = total == 0 ? List.of()
                : batchMapper.selectVoPage(query, producerId, farmerId);
        list.forEach(this::fillListNames);
        return PageResult.of(total, query, list);
    }

    @Override
    public String exportCsv(BatchQuery query) {
        Long producerId = null;
        Long farmerId = null;
        if ("ENTERPRISE".equals(UserContext.getRole())) {
            producerId = UserContext.getUserId();
        } else if ("FARMER".equals(UserContext.getRole())) {
            farmerId = UserContext.getUserId();
        }
        List<BatchVO> list = batchMapper.selectForExport(query, producerId, farmerId, EXPORT_MAX_ROWS);
        if (list.size() >= EXPORT_MAX_ROWS) {
            log.warn("批次导出达到上限 {} 条，请缩小筛选条件", EXPORT_MAX_ROWS);
        }
        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("批次号,溯源码,产品,品类,产地基地,生产企业,生产日期,数量,单位,当前环节,状态,创建时间\n");
        for (BatchVO vo : list) {
            fillListNames(vo);
            sb.append(csv(vo.getBatchNo())).append(',')
                    .append(csv(vo.getTraceCode())).append(',')
                    .append(csv(vo.getProductName())).append(',')
                    .append(csv(vo.getCategoryName())).append(',')
                    .append(csv(vo.getBaseName())).append(',')
                    .append(csv(vo.getProducerOrg())).append(',')
                    .append(vo.getProduceDate() == null ? "" : vo.getProduceDate()).append(',')
                    .append(vo.getQuantity() == null ? "" : vo.getQuantity()).append(',')
                    .append(csv(vo.getUnit())).append(',')
                    .append(csv(vo.getCurrentStageName())).append(',')
                    .append(csv(vo.getStatusName())).append(',')
                    .append(vo.getCreatedAt() == null ? ""
                            : vo.getCreatedAt().format(java.time.format.DateTimeFormatter
                            .ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .append('\n');
        }
        return sb.toString();
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        String v = value.replace("\"", "\"\"");
        return v.contains(",") || v.contains("\"") || v.contains("\n") ? "\"" + v + "\"" : v;
    }

    @Override
    public BatchDetailVO detail(Long id) {
        BatchDetailVO vo = batchMapper.selectDetail(id);
        if (vo == null) {
            throw BusinessException.notFound("批次不存在");
        }
        checkViewPermission(vo);
        fillDetail(vo);
        return vo;
    }

    /**
     * 详情权限：管理员/监管员可查看全部；企业限本企业、农户限本基地。
     * 消费者不再放行——经营信息（产量、客户、物流、质检原始报告）不属于公开字段，
     * 消费者只能通过溯源码走 /api/trace/query 的购买凭证校验。
     */
    private void checkViewPermission(BatchDetailVO vo) {
        String role = UserContext.getRole();
        if ("ADMIN".equals(role) || "REGULATOR".equals(role)) {
            return;
        }
        if ("ENTERPRISE".equals(role)) {
            if (!UserContext.getUserId().equals(vo.getProducerId())) {
                throw BusinessException.forbidden("只能查看本企业的批次");
            }
            return;
        }
        if ("FARMER".equals(role)) {
            if (vo.getBaseId() == null) {
                throw BusinessException.forbidden("该批次未关联基地，农户无权查看");
            }
            FarmBase base = baseMapper.selectById(vo.getBaseId());
            if (base == null || !UserContext.getUserId().equals(base.getManagerId())) {
                throw BusinessException.forbidden("只能查看自己基地的批次");
            }
            return;
        }
        throw BusinessException.forbidden("当前角色无权查看批次经营信息，请通过溯源码查询");
    }

    // ------------------------------------------------------------------
    // 创建批次
    // ------------------------------------------------------------------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchDetailVO create(BatchCreateDTO dto) {
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw BusinessException.notFound("产品不存在");
        }
        if (!UserContext.isAdmin() && !product.getProducerId().equals(UserContext.getUserId())) {
            throw BusinessException.forbidden("只能为本企业的产品创建批次");
        }

        LocalDate produceDate = dto.getProduceDate();
        String prefix = traceCodeUtils.datePrefix(produceDate);
        int seq = batchMapper.countByCodePrefix(prefix) + 1;

        TraceBatch batch = new TraceBatch();
        batch.setProductId(product.getId());
        batch.setBaseId(dto.getBaseId() != null ? dto.getBaseId() : product.getBaseId());
        batch.setProducerId(UserContext.getUserId());
        batch.setProduceDate(produceDate);
        batch.setQuantity(dto.getQuantity());
        batch.setUnit(dto.getUnit() == null || dto.getUnit().isBlank()
                ? (product.getUnit() == null ? "kg" : product.getUnit()) : dto.getUnit());
        batch.setCurrentStage(BatchStage.DRAFT.getCode());
        batch.setStatus(BatchStatus.DRAFT);
        batch.setRemark(dto.getRemark());

        // 溯源码唯一：并发或历史数据导致冲突时递增序列重试
        for (int attempt = 0; attempt < 5; attempt++) {
            batch.setTraceCode(traceCodeUtils.generateTraceCode(produceDate, seq));
            batch.setBatchNo(traceCodeUtils.generateBatchNo(produceDate, seq));
            try {
                batchMapper.insert(batch);
                log.info("创建批次成功: {} / {} by {}", batch.getBatchNo(), batch.getTraceCode(),
                        UserContext.getUserId());
                return detail(batch.getId());
            } catch (DuplicateKeyException e) {
                log.warn("溯源码冲突，重试第 {} 次: {}", attempt + 1, batch.getTraceCode());
                seq++;
            }
        }
        throw BusinessException.conflict("溯源码生成冲突，请稍后重试");
    }

    // ------------------------------------------------------------------
    // 状态机推进
    // ------------------------------------------------------------------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchDetailVO advance(Long id, AdvanceDTO dto) {
        TraceBatch batch = requireBatch(id);
        if (BatchStatus.RECALLED.equals(batch.getStatus())) {
            throw BusinessException.conflict("批次已召回，禁止继续流转");
        }
        checkOperatePermission(batch);

        BatchStage current = BatchStage.of(batch.getCurrentStage());
        BatchStage next = current.next();
        if (next == null) {
            throw BusinessException.conflict("批次已完成全部环节，无法继续推进");
        }

        // 质检前置校验：必须存在合格报告
        if (next == BatchStage.INSPECTED && inspectionMapper.countPassByBatchId(id) == 0) {
            throw BusinessException.conflict("尚未提交合格的质检报告，无法进入质检环节");
        }
        // 物流前置校验：必须先登记物流信息
        if (next == BatchStage.SHIPPED && logisticsMapper.countByBatchId(id) == 0) {
            throw BusinessException.conflict("请先登记物流信息，再推进到物流环节");
        }

        // 先争取状态转换权，成功后再写环节流水：并发下只有一个事务能推进成功，
        // 另一个会因影响行数为 0 直接失败，不会重复推进或覆盖召回状态
        String newStatus = BatchStatus.derive(next);
        int rows = batchMapper.updateStage(id, current.getCode(), next.getCode(), newStatus);
        if (rows == 0) {
            throw BusinessException.conflict("批次状态已变化（可能已被召回或被他人推进），请刷新后重试");
        }

        TraceRecord record = new TraceRecord();
        record.setBatchId(id);
        record.setStageType(next.getCode());
        record.setTitle(dto.getTitle());
        record.setContent(dto.getContent());
        record.setLocation(dto.getLocation());
        record.setImageUrls(dto.getImageUrls());
        record.setOperatorId(UserContext.getUserId());
        record.setRecordTime(dto.getRecordTime() == null ? LocalDateTime.now() : dto.getRecordTime());
        recordMapper.insert(record);

        cacheService.evict(TRACE_CACHE_PREFIX + batch.getTraceCode());

        log.info("批次推进: {} {} -> {} by {}", batch.getBatchNo(), current.getLabel(), next.getLabel(),
                UserContext.getUserId());
        return detail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recall(Long id, RecallDTO dto) {
        TraceBatch batch = requireBatch(id);
        if (BatchStatus.RECALLED.equals(batch.getStatus())) {
            throw BusinessException.conflict("该批次已处于召回状态");
        }
        if (BatchStatus.DRAFT.equals(batch.getStatus())) {
            throw BusinessException.conflict("草稿批次无需召回");
        }

        // 条件召回：并发下只有一个事务生效，重复召回不会写出多条召回记录
        if (batchMapper.recall(id) == 0) {
            throw BusinessException.conflict("该批次已处于召回状态");
        }

        TraceRecord record = new TraceRecord();
        record.setBatchId(id);
        record.setStageType("RECALLED");
        record.setTitle("批次召回");
        record.setContent(dto.getReason());
        record.setOperatorId(UserContext.getUserId());
        record.setRecordTime(LocalDateTime.now());
        recordMapper.insert(record);

        cacheService.evict(TRACE_CACHE_PREFIX + batch.getTraceCode());
        log.warn("批次召回: {} 原因: {} by {}", batch.getBatchNo(), dto.getReason(), UserContext.getUserId());
    }

    // ------------------------------------------------------------------
    // 质检 / 物流
    // ------------------------------------------------------------------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addInspection(Long id, InspectionDTO dto) {
        TraceBatch batch = requireBatch(id);
        if (BatchStatus.RECALLED.equals(batch.getStatus())) {
            throw BusinessException.conflict("批次已召回，不能再提交质检报告");
        }
        BatchStage stage = BatchStage.of(batch.getCurrentStage());
        if (stage.ordinal() < BatchStage.PROCESSED.ordinal()) {
            throw BusinessException.conflict("批次尚未完成加工，不能提交质检报告");
        }

        InspectionReport report = new InspectionReport();
        report.setBatchId(id);
        report.setInspectItem(dto.getInspectItem());
        report.setResult(dto.getResult());
        report.setInspectorId(UserContext.getUserId());
        report.setInspectDate(dto.getInspectDate());
        report.setReportFile(dto.getReportFile());
        report.setRemark(dto.getRemark());
        inspectionMapper.insert(report);

        // 不合格自动召回，冻结流转（条件更新，已被召回时静默跳过）
        if ("FAIL".equals(dto.getResult()) && batchMapper.recall(id) > 0) {
            TraceRecord record = new TraceRecord();
            record.setBatchId(id);
            record.setStageType("RECALLED");
            record.setTitle("质检不合格 · 自动召回");
            record.setContent(dto.getRemark() == null ? dto.getInspectItem() + " 检测不合格" : dto.getRemark());
            record.setOperatorId(UserContext.getUserId());
            record.setRecordTime(LocalDateTime.now());
            recordMapper.insert(record);
            log.warn("质检不合格，批次自动召回: {}", batch.getBatchNo());
        }

        cacheService.evict(TRACE_CACHE_PREFIX + batch.getTraceCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addLogistics(Long id, LogisticsDTO dto) {
        TraceBatch batch = requireBatch(id);
        checkOperatePermission(batch);
        if (BatchStatus.RECALLED.equals(batch.getStatus())) {
            throw BusinessException.conflict("批次已召回，不能登记物流");
        }
        BatchStage stage = BatchStage.of(batch.getCurrentStage());
        if (stage.ordinal() < BatchStage.PROCESSED.ordinal()) {
            throw BusinessException.conflict("批次尚未完成加工，不能登记物流");
        }

        Logistics logistics = new Logistics();
        logistics.setBatchId(id);
        logistics.setCarrier(dto.getCarrier());
        logistics.setTrackingNo(dto.getTrackingNo());
        logistics.setFromLocation(dto.getFromLocation());
        logistics.setToLocation(dto.getToLocation());
        logistics.setShipTime(dto.getShipTime() == null ? LocalDateTime.now() : dto.getShipTime());
        logistics.setReceiveTime(dto.getReceiveTime());
        logistics.setStatus(dto.getStatus() == null || dto.getStatus().isBlank()
                ? (dto.getReceiveTime() == null ? "SHIPPING" : "DELIVERED") : dto.getStatus());
        logisticsMapper.insert(logistics);

        cacheService.evict(TRACE_CACHE_PREFIX + batch.getTraceCode());
        log.info("登记物流: {} 运单 {}", batch.getBatchNo(), dto.getTrackingNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        TraceBatch batch = requireBatch(id);
        if (!BatchStatus.DRAFT.equals(batch.getStatus())) {
            throw BusinessException.conflict("只有草稿状态的批次可以删除");
        }
        if (!UserContext.isAdmin() && !batch.getProducerId().equals(UserContext.getUserId())) {
            throw BusinessException.forbidden("只能删除本企业的批次");
        }
        batchMapper.deleteById(id);
        cacheService.evict(TRACE_CACHE_PREFIX + batch.getTraceCode());
        log.info("删除草稿批次: {}", batch.getBatchNo());
    }

    // ------------------------------------------------------------------
    // 内部方法
    // ------------------------------------------------------------------

    private TraceBatch requireBatch(Long id) {
        TraceBatch batch = batchMapper.selectById(id);
        if (batch == null) {
            throw BusinessException.notFound("批次不存在");
        }
        return batch;
    }

    /**
     * 数据权限：管理员/监管员可操作全部；企业限本企业批次；农户限本基地批次
     */
    private void checkOperatePermission(TraceBatch batch) {
        String role = UserContext.getRole();
        if ("ADMIN".equals(role) || "REGULATOR".equals(role)) {
            return;
        }
        if ("ENTERPRISE".equals(role)) {
            if (!batch.getProducerId().equals(UserContext.getUserId())) {
                throw BusinessException.forbidden("只能操作本企业创建的批次");
            }
            return;
        }
        if ("FARMER".equals(role)) {
            if (batch.getBaseId() == null) {
                throw BusinessException.forbidden("该批次未关联基地，农户无权操作");
            }
            FarmBase base = baseMapper.selectById(batch.getBaseId());
            if (base == null || !base.getManagerId().equals(UserContext.getUserId())) {
                throw BusinessException.forbidden("只能操作自己基地的批次");
            }
            return;
        }
        throw BusinessException.forbidden("当前角色无权执行该操作");
    }

    private void fillListNames(BatchVO vo) {
        vo.setCurrentStageName(stageName(vo.getCurrentStage()));
        vo.setStatusName(BatchStatus.labelOf(vo.getStatus()));
    }

    private void fillDetail(BatchDetailVO vo) {
        vo.setCurrentStageName(stageName(vo.getCurrentStage()));
        vo.setStatusName(BatchStatus.labelOf(vo.getStatus()));

        BatchStage current = BatchStage.of(vo.getCurrentStage());
        BatchStage next = BatchStatus.RECALLED.equals(vo.getStatus()) ? null : current.next();
        if (next != null) {
            vo.setNextStage(next.getCode());
            vo.setNextStageName(next.getLabel());
        }

        List<RecordVO> records = recordMapper.selectByBatchId(vo.getId());
        records.forEach(r -> r.setStageName(stageName(r.getStageType())));
        vo.setRecords(records);

        List<InspectionVO> inspections = inspectionMapper.selectByBatchId(vo.getId());
        inspections.forEach(i -> i.setResultName("PASS".equals(i.getResult()) ? "合格" : "不合格"));
        vo.setInspections(inspections);

        List<LogisticsVO> logistics = logisticsMapper.selectByBatchId(vo.getId());
        logistics.forEach(l -> l.setStatusName("DELIVERED".equals(l.getStatus()) ? "已签收" : "运输中"));
        vo.setLogistics(logistics);
    }

    /**
     * 环节中文名：RECALLED 是特殊流水类型，不在状态机内
     */
    static String stageName(String code) {
        if (code == null) {
            return "";
        }
        if ("RECALLED".equals(code)) {
            return "召回";
        }
        if ("PATROL".equals(code)) {
            return "巡检";
        }
        try {
            return BatchStage.of(code).getLabel();
        } catch (BusinessException e) {
            return code;
        }
    }
}
