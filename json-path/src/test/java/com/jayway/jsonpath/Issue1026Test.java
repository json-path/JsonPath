package com.jayway.jsonpath;

import com.jayway.jsonpath.spi.json.GsonJsonProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue1026Test {
    @Test
    public void stringAndEmptyString() {
        assertEquals(3, (Object) JsonPath.read("{\"s\":\"abc\"}", "$.s.length()"));
        assertEquals(0, (Object) JsonPath.read("{\"s\":\"\"}", "$.s.length()"));
    }

    @Test
    public void providerAndArray() {
        Configuration config = Configuration.builder().jsonProvider(new GsonJsonProvider()).build();
        Number size = JsonPath.using(config).parse("{\"s\":\"abc\"}").read("$.s.length()");
        assertEquals(3, size.intValue());
        assertEquals(2, (Object) JsonPath.read("[1,2]", "$.length()"));
    }
}
