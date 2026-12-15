package com.agritrace.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("溯源码生成与校验位单元测试")
class TraceCodeUtilsTest {

    private TraceCodeUtils utils;

    @BeforeEach
    void setUp() {
        utils = new TraceCodeUtils();
        ReflectionTestUtils.setField(utils, "provincePrefix", "GZ");
    }

    @Test
    @DisplayName("生成 17 位溯源码且校验位合法")
    void generateAndVerifyValidCode() {
        String code = utils.generateTraceCode(LocalDate.of(2026, 9, 18), 123);
        assertEquals(17, code.length());
        assertTrue(code.startsWith("GZ20260918000123"));
        assertTrue(TraceCodeUtils.verify(code));
    }

    @Test
    @DisplayName("篡改任意一位后校验失败")
    void tamperedCodeFailsVerification() {
        String code = utils.generateTraceCode(LocalDate.of(2026, 10, 8), 201);
        char last = code.charAt(16);
        char wrong = last == '9' ? '0' : (char) (last + 1);
        assertFalse(TraceCodeUtils.verify(code.substring(0, 16) + wrong));
        assertFalse(TraceCodeUtils.verify("SHORT"));
        assertFalse(TraceCodeUtils.verify(null));
    }

    @Test
    @DisplayName("批次号格式符合 BTyyyyMMdd-NNN")
    void batchNoFormat() {
        assertEquals("BT20260918-005", utils.generateBatchNo(LocalDate.of(2026, 9, 18), 5));
        assertEquals("GZ20260918", utils.datePrefix(LocalDate.of(2026, 9, 18)));
    }
}
