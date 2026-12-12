package top.wjstar.util;

import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class CommonUtilTest {

    @Test
    public void picksFirstAddressEvenForShortProxyChains() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "1.1.1.1,2.2.2.2");
        request.addHeader("Proxy-Client-IP", "192.0.2.1");

        assertEquals("1.1.1.1", CommonUtil.getIpAddr(request));
    }

    @Test
    public void skipsBlankAndUnknownHeadersAndPreservesIpv6() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", " UnKnOwN ");
        request.addHeader("Proxy-Client-IP", "  ");
        request.addHeader("WL-Proxy-Client-IP", " 2001:db8::1 , 192.0.2.2");

        assertEquals("2001:db8::1", CommonUtil.getIpAddr(request));
    }

    @Test
    public void fallsBackToRemoteAddress() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("192.0.2.3");

        assertEquals("192.0.2.3", CommonUtil.getIpAddr(request));
    }

    @Test
    public void readsFirstHeaderValueAndHandlesUnavailableEnumeration() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Test", "first");
        request.addHeader("X-Test", "second");

        assertEquals(Map.of("X-Test", "first"), CommonUtil.getAllRequestHeader(request));
        assertTrue(CommonUtil.getAllRequestHeader(mock(HttpServletRequest.class)).isEmpty());
    }

    @Test
    public void preservesUppercaseUtf8DigestAndNullInput() {
        assertEquals("A7BAC2239FCDCB3A067903D8077C4A07", CommonUtil.md5("中文"));
        assertNull(CommonUtil.md5(null));
    }

    @Test
    public void generatesRequestedFormatsAndHandlesNonPositiveLengths() {
        assertTrue(CommonUtil.getRandomCode(6).matches("[0-9]{6}"));
        assertTrue(CommonUtil.getStringNumRandom(32).matches("[0-9A-Za-z]{32}"));
        assertEquals("", CommonUtil.getRandomCode(0));
        assertEquals("", CommonUtil.getStringNumRandom(-1));
        assertTrue(CommonUtil.generateUUID().matches("[0-9a-f]{32}"));
    }

    @Test
    public void writesUtf8JsonAndFlushesResponse() throws UnsupportedEncodingException {
        MockHttpServletResponse response = new MockHttpServletResponse();
        CommonUtil.sendJsonMessage(response, Map.of("message", "中文"));

        assertEquals("{\"message\":\"中文\"}", response.getContentAsString());
        assertTrue(response.isCommitted());
    }
}
