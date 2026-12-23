package com.jayway.jsonpath;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Issue742Test {
    @Test
    public void leftSideAlsoRequiresFinalPredicate() {
        Filter either = Filter.filter(ctx -> true).or(ctx -> false);
        assertFalse(either.and(ctx -> false).apply(null));
        assertTrue(either.and(ctx -> true).apply(null));
        assertTrue(either.apply(null));
    }

    @Test
    public void filterRoundTrip() {
        Filter f = Filter.filter(Criteria.where("a").eq(1)).or(Criteria.where("b").eq(1))
                .and(Criteria.where("c").eq(1));
        String json = "[{\"a\":1,\"c\":0},{\"b\":1,\"c\":1}]";
        List<?> matches = JsonPath.read(json, "$[?]", f);
        assertEquals(1, matches.size());
        assertEquals(matches, JsonPath.read(json, "$" + f));
    }
}
