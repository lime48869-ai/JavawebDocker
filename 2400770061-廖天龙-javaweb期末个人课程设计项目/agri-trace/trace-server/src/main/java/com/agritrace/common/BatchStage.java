package com.agritrace.common;

import com.agritrace.exception.BusinessException;
import lombok.Getter;

import java.util.Arrays;

/**
 * 批次环节状态机。
 * <pre>
 * DRAFT → PLANTED → HARVESTED → PROCESSED → INSPECTED → STORED → SHIPPED → SOLD
 * </pre>
 * 只能顺序推进，不可跳跃、不可回退；RECALLED 是批次状态（status）而非环节。
 */
@Getter
public enum BatchStage {

    DRAFT("DRAFT", "草稿", "批次已创建，等待登记首个环节"),
    PLANTED("PLANTED", "种植", "完成定植、施肥、田间管护等种植环节"),
    HARVESTED("HARVESTED", "采摘", "完成采收、初选与预冷"),
    PROCESSED("PROCESSED", "加工", "完成清洗、分选、包装等加工环节"),
    INSPECTED("INSPECTED", "质检", "监管员出具合格质检报告"),
    STORED("STORED", "仓储", "完成入库储存"),
    SHIPPED("SHIPPED", "物流", "完成发货运输"),
    SOLD("SOLD", "销售", "完成终端销售，批次终结");

    private final String code;
    private final String label;
    private final String description;

    BatchStage(String code, String label, String description) {
        this.code = code;
        this.label = label;
        this.description = description;
    }

    public static BatchStage of(String code) {
        return Arrays.stream(values())
                .filter(s -> s.code.equalsIgnoreCase(code))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST, "未知的环节类型：" + code));
    }

    /** 下一个合法环节，终态返回 null */
    public BatchStage next() {
        int idx = ordinal();
        return idx + 1 < values().length ? values()[idx + 1] : null;
    }

    public boolean isTerminal() {
        return this == SOLD;
    }
}
