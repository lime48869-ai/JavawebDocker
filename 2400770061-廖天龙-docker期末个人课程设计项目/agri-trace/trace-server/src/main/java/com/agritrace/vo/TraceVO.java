package com.agritrace.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 公开溯源结果（免登录），只暴露对外可见字段，不含内部主键与操作人 id
 */
@Data
public class TraceVO {

    private String traceCode;
    private String batchNo;
    private String productName;
    private String spec;
    private String categoryName;
    private String coverUrl;
    private String description;
    private String baseName;
    private String baseLocation;
    private String producerOrg;
    private LocalDate produceDate;
    private BigDecimal quantity;
    private String unit;
    private String currentStage;
    private String currentStageName;
    private String status;
    private String statusName;
    private String remark;
    private long queryCount;

    /** 授权核验通道：TICKET / SERVICE / STAFF / PUBLIC */
    private String verifiedBy;

    /** true 表示本次查询未通过购买校验，只返回提示，不含履历数据 */
    private Boolean needProof;
    private String message;

    private List<RecordVO> records = new ArrayList<>();
    private List<InspectionVO> inspections = new ArrayList<>();
    private List<LogisticsVO> logistics = new ArrayList<>();
}
