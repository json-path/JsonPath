package com.jayway.jsonpath.internal.function;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.EvaluationListener;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FunctionParameterIsolationTest {

    @Test
    void distinctDocumentsCanHaveTheSameStringRepresentation() {
        JsonPath path = JsonPath.compile("concat(\"/\", $.key)");
        Map<String, String> first = Map.of("key", "a, other=b");
        Map<String, String> second = new LinkedHashMap<>();
        second.put("key", "a");
        second.put("other", "b");

        assertThat(first.toString()).isEqualTo(second.toString());
        assertThat(path.<String>read(first)).isEqualTo("/a, other=b");
        assertThat(path.<String>read(second)).isEqualTo("/a");
    }

    @Test
    void nestedReadDoesNotReplaceTheOuterFunctionsFirstArgument() {
        JsonPath path = JsonPath.compile("concat($.first, $.last)");
        Configuration config = Configuration.builder().evaluationListener(found -> {
            if ("Smith".equals(found.result())) {
                String nested = path.read(Map.of("first", "Alan", "last", "Turing"));
                assertThat(nested).isEqualTo("AlanTuring");
            }
            return EvaluationListener.EvaluationContinuation.CONTINUE;
        }).build();

        String result = path.read(Map.of("first", "Ada", "last", "Smith"), config);

        assertThat(result).isEqualTo("AdaSmith");
    }
}
