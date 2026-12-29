package com.jayway.jsonpath.internal.function;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.jayway.jsonpath.BaseTest.JAKARTA_JSON_CONFIGURATION;
import static com.jayway.jsonpath.BaseTest.JAKARTA_JSON_RW_CONFIGURATION;
import static com.jayway.jsonpath.BaseTest.JETTISON_CONFIGURATION;
import static com.jayway.jsonpath.BaseTest.TAPESTRY_JSON_CONFIGURATION;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonFunctionParameterTest {
    private static final String DOCUMENT = "{\"input\":\"foo\",\"numbers\":[1,2]}";

    static Stream<Configuration> configurations() {
        return Stream.of(JAKARTA_JSON_CONFIGURATION, JETTISON_CONFIGURATION, TAPESTRY_JSON_CONFIGURATION);
    }

    private Object read(Configuration configuration, String expression) {
        // A cached path can retain the provider that first bound its literal parameters.
        return JsonPath.using(configuration).parse(DOCUMENT).read(JsonPath.compile(expression));
    }

    @ParameterizedTest
    @MethodSource("configurations")
    void concatWithStringLiteral(Configuration configuration) {
        assertEquals("prefix.foo", read(configuration, "$.concat(\"prefix.\", $.input)"));
    }

    @ParameterizedTest
    @MethodSource("configurations")
    void concatDecodesJsonEscapes(Configuration configuration) {
        assertEquals("a\nb.c\\dfoo", read(configuration, "$.concat(\"a\\nb\\u002ec\\\\d\", $.input)"));
    }

    @ParameterizedTest
    @MethodSource("configurations")
    void concatWithArrayAndStringLiteral(Configuration configuration) {
        assertEquals("12.foo", read(configuration, "$.concat($.numbers, \".\", $.input)"));
    }

    static Stream<Configuration> mutableConfigurations() {
        return Stream.of(JAKARTA_JSON_RW_CONFIGURATION, JETTISON_CONFIGURATION, TAPESTRY_JSON_CONFIGURATION);
    }

    @ParameterizedTest
    @MethodSource("mutableConfigurations")
    void appendPreservesNumericString(Configuration configuration) {
        assertEquals("3", read(configuration, "$.numbers.append(\"3\").last()"));
    }
}
