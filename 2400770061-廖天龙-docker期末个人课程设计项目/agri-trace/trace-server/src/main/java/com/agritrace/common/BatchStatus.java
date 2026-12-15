package com.agritrace.common;

/**
 * 批次生命周期状态
 */
public final class BatchStatus {

    public static final String DRAFT = "DRAFT";
    public static final String ACTIVE = "ACTIVE";
    public static final String FINISHED = "FINISHED";
    public static final String RECALLED = "RECALLED";

    private BatchStatus() {
    }

    public static String labelOf(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case DRAFT -> "草稿";
            case ACTIVE -> "在途";
            case FINISHED -> "已完结";
            case RECALLED -> "已召回";
            default -> status;
        };
    }

    /**
     * 根据当前环节推导批次状态：草稿 / 在途 / 已完结
     */
    public static String derive(BatchStage stage) {
        if (stage == BatchStage.DRAFT) {
            return DRAFT;
        }
        if (stage == BatchStage.SOLD) {
            return FINISHED;
        }
        return ACTIVE;
    }
}
