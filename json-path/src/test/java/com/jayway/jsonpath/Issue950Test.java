package com.jayway.jsonpath;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class Issue950Test {
    @Test
    public void bounded() {
        String json = "[0,1,2,3,4]";
        assertEquals(Arrays.asList(0, 2), JsonPath.read(json, "$[0:3:2]"));
        assertEquals(Arrays.asList(4, 2, 0), JsonPath.read(json, "$[::-2]"));
        assertEquals(Arrays.asList(3, 1), JsonPath.read(json, "$[-2:-6:-2]"));
        assertEquals(Arrays.asList(1, 2), JsonPath.read(json, "$[1:3]"));
    }

    @Test
    public void edgeCases() {
        assertEquals(Collections.emptyList(), JsonPath.read("[1,2]", "$[::0]"));
        assertEquals(Collections.singletonList(2), JsonPath.read("[1,2]", "$[1::2147483647]"));
        assertThrows(InvalidPathException.class, () -> JsonPath.compile("$[0:3:1:2]"));
        assertEquals("$[0:3:2]", JsonPath.compile("$[0:3:2]").getPath());
    }
}
