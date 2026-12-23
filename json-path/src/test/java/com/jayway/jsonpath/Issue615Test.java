package com.jayway.jsonpath;

import com.jayway.jsonpath.spi.json.GsonJsonProvider;
import com.jayway.jsonpath.spi.mapper.GsonMappingProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class Issue615Test {
    @Test
    public void lengthResult() {
        Configuration config = Configuration.builder().mappingProvider(new GsonMappingProvider()).build();
        DocumentContext doc = JsonPath.using(config).parse("{\"items\":[0,1,2,3]}");
        assertEquals(Integer.valueOf(4), doc.read("$.items.length()", Integer.class));
        assertEquals(Long.valueOf(4), doc.read("$.items.length()", new TypeRef<Long>() {}));
    }

    @Test
    public void gsonElement() {
        Configuration config = Configuration.builder().jsonProvider(new GsonJsonProvider())
                .mappingProvider(new GsonMappingProvider()).build();
        assertEquals(5, JsonPath.using(config).parse("{\"id\":5}").read("$.id", Integer.class).intValue());
    }
}
