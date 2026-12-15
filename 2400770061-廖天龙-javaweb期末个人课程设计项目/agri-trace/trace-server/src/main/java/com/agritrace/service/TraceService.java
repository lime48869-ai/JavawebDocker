package com.agritrace.service;

import com.agritrace.vo.BatchVO;
import com.agritrace.vo.TraceVO;

import java.util.List;

public interface TraceService {

    /** 公开溯源查询（免登录，带 Redis 缓存） */
    TraceVO query(String traceCode, String ip);

    /** 热门溯源码（首页展示） */
    List<BatchVO> hot(int limit);

    /** 校验溯源码是否存在，不存在抛 404（二维码等场景使用） */
    void ensureExists(String traceCode);
}
