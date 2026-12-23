package com.jayway.jsonpath;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class Issue446Test {
    @Test
    public void recursiveDescent() {
        assertEquals(JsonPath.compile("$..id").getPath(), JsonPath.compile("..id").getPath());
        assertEquals(Arrays.asList(1, 2), JsonPath.read("{\"id\":1,\"nested\":{\"id\":2}}", "..id"));
    }

    @Test
    public void singleDot() {
        assertEquals("$['id']", JsonPath.compile(".id").getPath());
        assertEquals("$['id']", JsonPath.compile("id").getPath());
        assertEquals("$['id']", JsonPath.compile("$.id").getPath());
    }
}
