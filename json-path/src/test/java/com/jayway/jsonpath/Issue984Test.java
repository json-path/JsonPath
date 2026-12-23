package com.jayway.jsonpath;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class Issue984Test {
    @Test
    public void allMissing() {
        assertThrows(PathNotFoundException.class, () -> JsonPath.read("{\"a\":1}", "$['b','c']"));
        Configuration conf = Configuration.defaultConfiguration().addOptions(Option.ALWAYS_RETURN_LIST, Option.SUPPRESS_EXCEPTIONS);
        List<?> result = JsonPath.using(conf).parse("{\"a\":1}").read("$['b','c']");
        assertTrue(result.isEmpty());
    }

    @Test
    public void explicitNull() {
        Map<?, ?> result = JsonPath.read("{\"a\":null}", "$['a','b']");
        assertTrue(result.containsKey("a"));
        assertNull(result.get("a"));
        assertFalse(result.containsKey("b"));
    }
}
