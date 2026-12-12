package top.wjstar.util;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class JsonUtilTest {

    @Test
    public void convertsBetweenObjectsAndJson() {
        assertEquals("\"中文\"", JsonUtil.obj2Json("中文"));
        assertEquals("中文", JsonUtil.json2Obj("\"中文\"", String.class));
        assertEquals(List.of("中文"), JsonUtil.json2List("[\"中文\"]", String.class));
        assertArrayEquals("\"中文\"".getBytes(StandardCharsets.UTF_8), JsonUtil.obj2Bytes("中文"));
        assertEquals("中文", JsonUtil.bytes2Obj("\"中文\"".getBytes(StandardCharsets.UTF_8), String.class));
    }

    @Test
    public void returnsFallbackValuesAndWritesNothingToStandardErrorOnFailure() {
        ByteArrayOutputStream errorOutput = new ByteArrayOutputStream();
        PrintStream originalError = System.err;
        System.setErr(new PrintStream(errorOutput, true));
        try {
            assertNull(JsonUtil.obj2Json(new BrokenBean()));
            assertNull(JsonUtil.json2Obj("{", String.class));
            assertTrue(JsonUtil.json2List("{", String.class).isEmpty());
            assertNull(JsonUtil.obj2Bytes(new BrokenBean()));
            assertNull(JsonUtil.bytes2Obj("{".getBytes(StandardCharsets.UTF_8), String.class));
        } finally {
            System.setErr(originalError);
        }
        assertEquals("", errorOutput.toString());
    }

    public static class BrokenBean {

        public String getValue() {
            throw new IllegalStateException("serialization failure");
        }
    }
}
