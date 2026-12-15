package com.agritrace.config;

import com.agritrace.mapper.SysUserMapper;
import com.agritrace.utils.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("溯源码跨系统访问控制与 HMAC 票据验签测试")
class TraceAccessVerifierTest {

    @Mock
    private JwtUtils jwtUtils;
    @Mock
    private SysUserMapper userMapper;

    private TraceAccessVerifier verifier;

    @BeforeEach
    void setUp() {
        verifier = new TraceAccessVerifier(jwtUtils, userMapper);
        ReflectionTestUtils.setField(verifier, "enabled", true);
        ReflectionTestUtils.setField(verifier, "secret", "agri-trace-order-2026");
    }

    @Test
    @DisplayName("服务间共享密钥放行并返回 SERVICE 通道")
    void allowsInternalServiceHeader() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader(TraceAccessVerifier.HEADER_SERVICE, "agri-trace-order-2026");
        assertEquals("SERVICE", verifier.verifyChannel("GZ202609180001231", req));
    }

    @Test
    @DisplayName("合法 HMAC 票据可通过 Header 或 Query 参数验签")
    void allowsValidTicketViaHeaderOrParam() {
        String code = "GZ202609180001231";
        long expire = System.currentTimeMillis() / 1000 + 300;
        String ticket = expire + "." + verifier.sign(code + "|" + expire);

        MockHttpServletRequest headerReq = new MockHttpServletRequest();
        headerReq.addHeader(TraceAccessVerifier.HEADER_TICKET, ticket);
        assertEquals("TICKET", verifier.verifyChannel(code, headerReq));

        MockHttpServletRequest paramReq = new MockHttpServletRequest();
        paramReq.setParameter("ticket", ticket);
        assertEquals("TICKET", verifier.verifyChannel(code, paramReq));
    }

    @Test
    @DisplayName("过期、篡改或跨码复用的票据一律拒绝")
    void rejectsExpiredOrTamperedTicket() {
        String code = "GZ202609180001231";
        long expired = System.currentTimeMillis() / 1000 - 10;
        String expiredTicket = expired + "." + verifier.sign(code + "|" + expired);

        MockHttpServletRequest req1 = new MockHttpServletRequest();
        req1.addHeader(TraceAccessVerifier.HEADER_TICKET, expiredTicket);
        assertNull(verifier.verifyChannel(code, req1));

        long validExp = System.currentTimeMillis() / 1000 + 300;
        String otherCodeTicket = validExp + "." + verifier.sign("GZ202609220004565|" + validExp);
        MockHttpServletRequest req2 = new MockHttpServletRequest();
        req2.addHeader(TraceAccessVerifier.HEADER_TICKET, otherCodeTicket);
        assertNull(verifier.verifyChannel(code, req2));
    }

    @Test
    @DisplayName("空密钥配置下绝不放行空 Header")
    void blankSecretNeverAllows() {
        ReflectionTestUtils.setField(verifier, "secret", "");
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader(TraceAccessVerifier.HEADER_SERVICE, "");
        assertFalse(verifier.allowed("GZ202609180001231", req));
    }
}
