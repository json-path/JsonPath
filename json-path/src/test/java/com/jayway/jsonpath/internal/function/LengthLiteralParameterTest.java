package com.jayway.jsonpath.internal.function;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * length() with a literal (non-path) parameter must not fail with a NullPointerException.
 */
public class LengthLiteralParameterTest {

    private static final String JSON = "{\"a\":[1,2,3]}";

    @Test
    public void numberLiteralParameterIsIgnored() {
        Assertions.assertEquals(3, (int) JsonPath.parse(JSON).read("$.a.length(1)"));
    }

    @Test
    public void stringLiteralParameterIsIgnored() {
        Assertions.assertEquals(3, (int) JsonPath.parse(JSON).read("$.a.length(\"x\")"));
    }

    @Test
    public void arrayLiteralParameterIsIgnored() {
        Assertions.assertEquals(3, (int) JsonPath.parse(JSON).read("$.a.length([1,2])"));
    }
}
