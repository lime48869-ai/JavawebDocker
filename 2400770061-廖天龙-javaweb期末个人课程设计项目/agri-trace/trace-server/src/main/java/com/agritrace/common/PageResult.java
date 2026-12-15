package com.agritrace.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回结构
 */
@Data
public class PageResult<T> implements Serializable {

    private long total;
    private int pageNum;
    private int pageSize;
    private List<T> list;

    public PageResult() {
    }

    public PageResult(long total, int pageNum, int pageSize, List<T> list) {
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.list = list;
    }

    public static <T> PageResult<T> of(long total, PageQuery query, List<T> list) {
        return new PageResult<>(total, query.getPageNum(), query.getPageSize(), list);
    }
}
