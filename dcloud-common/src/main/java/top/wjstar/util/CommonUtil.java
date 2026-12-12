package top.wjstar.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.SecureRandom;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * @author wxvirus
 */
@Slf4j
public final class CommonUtil {

    private static final List<String> IP_HEADERS = List.of(
            "X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP");
    private static final String DIGITS = "0123456789";
    private static final String ALPHANUMERIC = DIGITS + "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CommonUtil() {
    }

    public static String getIpAddr(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        for (String header : IP_HEADERS) {
            String firstAddress = StringUtils.substringBefore(request.getHeader(header), ",");
            String address = StringUtils.trimToEmpty(firstAddress);
            if (!address.isEmpty() && !"unknown".equalsIgnoreCase(address)) {
                return address;
            }
        }
        return resolveRemoteAddress(request.getRemoteAddr());
    }

    private static String resolveRemoteAddress(String remoteAddress) {
        if (!"127.0.0.1".equals(remoteAddress)) {
            return StringUtils.defaultString(remoteAddress);
        }
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException exception) {
            log.warn("无法解析本机地址，回退到请求来源地址", exception);
            return remoteAddress;
        }
    }

    /**
     * 获取全部请求头
     *
     * @param request
     * @return
     */
    public static Map<String, String> getAllRequestHeader(HttpServletRequest request) {
        Enumeration<String> headerNames = request.getHeaderNames();
        Map<String, String> headers = new HashMap<>();
        if (headerNames == null) {
            return headers;
        }
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            headers.put(name, request.getHeader(name));
        }
        return headers;
    }

    @SuppressWarnings("java:S4790")
    public static String md5(String data) {
        return data == null ? null : DigestUtils.md5Hex(data).toUpperCase(Locale.ROOT);
    }

    public static String getRandomCode(int length) {
        return randomString(length, DIGITS);
    }

    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    public static String generateUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static String getStringNumRandom(int length) {
        return randomString(length, ALPHANUMERIC);
    }

    private static String randomString(int length, String alphabet) {
        if (length <= 0) {
            return "";
        }
        StringBuilder result = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            result.append(alphabet.charAt(RANDOM.nextInt(alphabet.length())));
        }
        return result.toString();
    }

    public static void sendJsonMessage(HttpServletResponse response, Object obj) {
        response.setContentType("application/json;charset=utf-8");
        try (PrintWriter writer = response.getWriter()) {
            writer.print(JsonUtil.obj2Json(obj));
            response.flushBuffer();
        } catch (IOException exception) {
            log.warn("写入 JSON 响应失败", exception);
        }
    }
}
