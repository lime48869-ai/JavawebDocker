package com.agritrace.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 溯源码 / 批次号生成器。
 * <p>
 * 溯源码格式：省份前缀(2) + yyyyMMdd(8) + 日期内序列(6) + 校验位(1)，共 17 位。
 * 校验位算法：各字符取值（0-9 为数字，A-Z 为 10-35）乘以位置权重(i+1)求和后对 10 取模。
 */
@Component
public class TraceCodeUtils {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Value("${agri.trace.province-prefix:GZ}")
    private String provincePrefix;

    /**
     * 生成溯源码
     *
     * @param produceDate 生产日期
     * @param seq         当日批次序列（从 1 开始）
     */
    public String generateTraceCode(LocalDate produceDate, int seq) {
        String base = provincePrefix + produceDate.format(DATE_FMT) + String.format("%06d", seq);
        return base + checkDigit(base);
    }

    /**
     * 生成批次号：BT + yyyyMMdd + "-" + 3 位序列
     */
    public String generateBatchNo(LocalDate produceDate, int seq) {
        return "BT" + produceDate.format(DATE_FMT) + "-" + String.format("%03d", seq);
    }

    /**
     * 溯源码前缀（用于统计当日序列）
     */
    public String datePrefix(LocalDate produceDate) {
        return provincePrefix + produceDate.format(DATE_FMT);
    }

    /**
     * 计算校验位
     */
    public static String checkDigit(String base) {
        int sum = 0;
        for (int i = 0; i < base.length(); i++) {
            char c = Character.toUpperCase(base.charAt(i));
            int v = Character.isDigit(c) ? c - '0' : c - 'A' + 10;
            sum += v * (i + 1);
        }
        return String.valueOf(sum % 10);
    }

    /**
     * 校验溯源码校验位是否合法
     */
    public static boolean verify(String traceCode) {
        if (traceCode == null || traceCode.length() != 17) {
            return false;
        }
        String base = traceCode.substring(0, 16);
        return checkDigit(base).equals(traceCode.substring(16));
    }
}
