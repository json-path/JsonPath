package com.jayway.jsonpath;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.jayway.jsonpath.JsonPath.parse;
import static com.jayway.jsonpath.JsonPath.using;
import static com.jayway.jsonpath.TestUtils.assertEvaluationThrows;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Deep scan is indefinite, so certain "illegal" actions become a no-op instead of a path evaluation exception.
 */
public class DeepScanTest extends BaseTest {

    @Test
    public void when_deep_scanning_non_array_subscription_is_ignored() {
        Object result = JsonPath.parse("{\"x\": [0,1,[0,1,2,3,null],null]}").read("$..[2][3]");
        assertThat(result).asList().containsOnly(3);
        result = JsonPath.parse("{\"x\": [0,1,[0,1,2,3,null],null], \"y\": [0,1,2]}").read("$..[2][3]");
        assertThat(result).asList().containsOnly(3);

        result = JsonPath.parse("{\"x\": [0,1,[0,1,2],null], \"y\": [0,1,2]}").read("$..[2][3]");
        assertThat(result).asList().isEmpty();
    }

    @Test
    public void when_deep_scanning_null_subscription_is_ignored() {
        Object result = JsonPath.parse("{\"x\": [null,null,[0,1,2,3,null],null]}").read("$..[2][3]");
        assertThat(result).asList().containsOnly(3);
        result = JsonPath.parse("{\"x\": [null,null,[0,1,2,3,null],null], \"y\": [0,1,null]}").read("$..[2][3]");
        assertThat(result).asList().containsOnly(3);
    }

    @Test
    public void when_deep_scanning_array_index_oob_is_ignored() {
        Object result = JsonPath.parse("{\"x\": [0,1,[0,1,2,3,10],null]}").read("$..[4]");
        assertThat(result).asList().containsOnly(10);

        result = JsonPath.parse("{\"x\": [null,null,[0,1,2,3]], \"y\": [null,null,[0,1]]}").read("$..[2][3]");
        assertThat(result).asList().containsOnly(3);
    }

    @Test
    public void definite_upstream_illegal_array_access_throws() {
        assertEvaluationThrows("{\"foo\": {\"bar\": null}}", "$.foo.bar.[5]", PathNotFoundException.class);
        assertEvaluationThrows("{\"foo\": {\"bar\": null}}", "$.foo.bar.[5, 10]", PathNotFoundException.class);

        assertEvaluationThrows("{\"foo\": {\"bar\": 4}}", "$.foo.bar.[5]", PathNotFoundException.class);
        assertEvaluationThrows("{\"foo\": {\"bar\": 4}}", "$.foo.bar.[5, 10]", PathNotFoundException.class);

        assertEvaluationThrows("{\"foo\": {\"bar\": []}}", "$.foo.bar.[5]", PathNotFoundException.class);
    }

    @Test
    public void when_deep_scanning_illegal_property_access_is_ignored() {
        Object result = JsonPath.parse("{\"x\": {\"foo\": {\"bar\": 4}}, \"y\": {\"foo\": 1}}").read("$..foo");
        assertThat(result).asList().hasSize(2);

        result = JsonPath.parse("{\"x\": {\"foo\": {\"bar\": 4}}, \"y\": {\"foo\": 1}}").read("$..foo.bar");
        assertThat(result).asList().containsOnly(4);
        result = JsonPath.parse("{\"x\": {\"foo\": {\"bar\": 4}}, \"y\": {\"foo\": 1}}").read("$..[*].foo.bar");
        assertThat(result).asList().containsOnly(4);
        result = JsonPath.parse("{\"x\": {\"foo\": {\"baz\": 4}}, \"y\": {\"foo\": 1}}").read("$..[*].foo.bar");
        assertThat(result).asList().isEmpty();
    }

    @Test
    public void when_deep_scanning_illegal_predicate_is_ignored() {
        Object result = JsonPath.parse("{\"x\": {\"foo\": {\"bar\": 4}}, \"y\": {\"foo\": 1}}").read(
                "$..foo[?(@.bar)].bar");
        assertThat(result).asList().containsOnly(4);

        result = JsonPath.parse("{\"x\": {\"foo\": {\"bar\": 4}}, \"y\": {\"foo\": 1}}").read(
                "$..[*]foo[?(@.bar)].bar");
        assertThat(result).asList().containsOnly(4);
    }

    @Test
    public void when_deep_scanning_require_properties_is_ignored_on_scan_target() {
        final Configuration conf = Configuration.defaultConfiguration().addOptions(Option.REQUIRE_PROPERTIES);

        Object result = JsonPath.parse("[{\"x\": {\"foo\": {\"x\": 4}, \"x\": null}, \"y\": {\"x\": 1}}, {\"x\": []}]").read(
                "$..x");
        assertThat(result).asList().hasSize(5);


        List<Integer> result1 = JsonPath.using(conf).parse("{\"foo\": {\"bar\": 4}}").read("$..foo.bar");
        assertThat(result1).containsExactly(4);

        assertEvaluationThrows("{\"foo\": {\"baz\": 4}}", "$..foo.bar", PathNotFoundException.class, conf);
    }

    @Test
    public void when_deep_scanning_require_properties_is_ignored_on_scan_target_but_not_on_children() {
        final Configuration conf = Configuration.defaultConfiguration().addOptions(Option.REQUIRE_PROPERTIES);

        assertEvaluationThrows("{\"foo\": {\"baz\": 4}}", "$..foo.bar", PathNotFoundException.class, conf);
    }

    @Test
    public void when_deep_scanning_leaf_multi_props_work() {
        Object result = JsonPath.parse("[{\"a\": \"a-val\", \"b\": \"b-val\", \"c\": \"c-val\"}, [1, 5], {\"a\": \"a-val\"}]").read(
                "$..['a', 'c']");
        // This is current deep scan semantics: only objects containing all properties specified in multiprops token are
        // considered.
        assertThat(result).asList().hasSize(1);
        result = ((List)result).get(0);

        assertThat(result).isInstanceOf(Map.class);
        assertThat((Map)result).hasSize(2).containsEntry("a", "a-val").containsEntry("c", "c-val");

        // But this semantics changes when DEFAULT_PATH_LEAF_TO_NULL comes into play.
        Configuration conf = Configuration.defaultConfiguration().addOptions(Option.DEFAULT_PATH_LEAF_TO_NULL);
        result = using(conf).parse("[{\"a\": \"a-val\", \"b\": \"b-val\", \"c\": \"c-val\"}, [1, 5], {\"a\": \"a-val\"}]").read(
                "$..['a', 'c']");
        // todo: deep equality test, but not tied to any json provider
        assertThat(result).asList().hasSize(2);
        for (final Object node : (List)result) {
            assertThat(node).isInstanceOf(Map.class);
            assertThat((Map)node).hasSize(2).containsEntry("a", "a-val");
        }
    }

    @Test
    public void deep_scan_wildcard_returns_all_book_titles() {
        List<String> titles = using(JACKSON_CONFIGURATION).parse(JSON_DOCUMENT)
                .read("$..*.title", new TypeRef<List<String>>() {});
        assertThat(titles).containsExactly(
                "Sayings of the Century", "Sword of Honour", "Moby Dick", "The Lord of the Rings");
    }

    @Test
    public void deep_scan_returns_only_the_requested_author() {
        List<String> authors = parse(JSON_DOCUMENT).read("$..[2].author");
        assertThat(authors).containsExactly("Herman Melville");
    }

    @Test
    public void deep_scan_respects_index_order_and_duplicates() {
        List<String> authors = parse(JSON_DOCUMENT).read("$..[2,0,2].author");
        assertThat(authors).containsExactly("Herman Melville", "Nigel Rees", "Herman Melville");
    }

    @Test
    public void deep_scan_applies_the_slice_before_reading_properties() {
        List<String> authors = parse(JSON_DOCUMENT).read("$..[1:3].author");
        assertThat(authors).containsExactly("Evelyn Waugh", "Herman Melville");
    }

    @ParameterizedTest
    @MethodSource("com.jayway.jsonpath.Configurations#configurations")
    public void deep_scan_resolves_negative_indexes_in_each_array(Configuration conf) {
        String json = "[[{\"id\":\"a\"},{\"id\":\"b\"}],[],[{\"id\":\"c\"}]]";
        List<String> ids = using(conf).parse(json).read("$..[-1].id", List.class);
        assertThat(ids).containsExactly("b", "c");
    }

    @Test
    public void deep_scan_does_not_require_properties_on_unselected_elements() {
        Configuration conf = JSON_SMART_CONFIGURATION.addOptions(Option.REQUIRE_PROPERTIES);
        List<Integer> ids = using(conf).parse("[{}, {\"id\":2}]").read("$..[1].id");
        assertThat(ids).containsExactly(2);
    }

    @Test
    public void deep_scan_updates_only_the_selected_branch() {
        DocumentContext document = parse("[{\"item\":{\"id\":1}},{\"item\":{\"id\":2}}]");
        document.set("$..[0].item.id", 3);
        assertThat(document.read("$[*].item.id", List.class)).containsExactly(3, 2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"$..[-2,1][?(@.id)]", "$..*[?(@.id == 2)]"})
    public void deep_scan_deletes_only_the_selected_element(String path) {
        DocumentContext document = parse("[{\"id\":1},{\"id\":2},{\"id\":3}]");
        document.delete(path);
        assertThat(document.read("$[*].id", List.class)).containsExactly(1, 3);
    }

    @Test
    public void deep_scan_applies_the_next_index_to_the_matching_array() {
        String json = "[[], [{\"id\":1},{\"id\":2}]]";
        List<Integer> ids = using(JSON_ORG_CONFIGURATION).parse(json).read("$..[?(@.length() != 1)][0].id", List.class);
        assertThat(ids).containsExactly(1);
    }

    @Test
    public void deep_scan_returns_only_matching_objects_when_the_array_matches() {
        String json = "[{\"price\":1,\"color\":\"red\"},{\"price\":2,\"color\":\"blue\"}]";
        List<String> colors = parse(json).read("$..[?(@.price != 1)].color");
        assertThat(colors).containsExactly("blue");
    }

    @Test
    public void deep_scan_counts_children_of_selected_elements() {
        DocumentContext document = parse("[{\"a\":1},{\"b\":2,\"c\":3}]");
        assertThat(document.read("$..*.*", List.class)).containsExactly(1, 2, 3);
        assertThat(document.read("$..*.length()", Integer.class)).isEqualTo(3);
        assertThat(document.read("$..[0].length()", Integer.class)).isEqualTo(1);
    }

    @Test
    public void require_single_property_ok() {

        List json = new ArrayList() {{
            add(singletonMap("a", "a0"));
            add(singletonMap("a", "a1"));
        }};

        Configuration configuration = JSON_SMART_CONFIGURATION.addOptions(Option.REQUIRE_PROPERTIES);

        Object result = JsonPath.using(configuration).parse(json).read("$..a");

        assertThat(result).asList().containsExactly("a0","a1");
    }

    @Test
    public void require_single_property() {

        List json = new ArrayList() {{
            add(singletonMap("a", "a0"));
            add(singletonMap("b", "b2"));
        }};

        Configuration configuration = JSON_SMART_CONFIGURATION.addOptions(Option.REQUIRE_PROPERTIES);

        Object result = JsonPath.using(configuration).parse(json).read("$..a");

        assertThat(result).asList().containsExactly("a0");
    }

    @Test
    public void require_multi_property_all_match() {

        final Map ab = new HashMap(){{
            put("a", "aa");
            put("b", "bb");
        }};

        List json = new ArrayList() {{
            add(ab);
            add(ab);
        }};

        Configuration configuration = JSON_SMART_CONFIGURATION.addOptions(Option.REQUIRE_PROPERTIES);

        List<Map<String, String>> result = JsonPath.using(configuration).parse(json).read("$..['a', 'b']");

        assertThat(result).containsExactly(ab, ab);
    }

    @Test
    public void require_multi_property_some_match() {

        final Map ab = new HashMap(){{
            put("a", "aa");
            put("b", "bb");
        }};

        final Map ad = new HashMap(){{
            put("a", "aa");
            put("d", "dd");
        }};

        List json = new ArrayList() {{
            add(ab);
            add(ad);
        }};

        Configuration configuration = JSON_SMART_CONFIGURATION.addOptions(Option.REQUIRE_PROPERTIES);

        List<Map<String, String>>  result = JsonPath.using(configuration).parse(json).read("$..['a', 'b']");

        assertThat(result).containsExactly(ab);
    }

    @Test
    public void scan_for_single_property() {
        final Map a = new HashMap(){{
            put("a", "aa");
        }};
        final Map b = new HashMap(){{
            put("b", "bb");
        }};
        final Map ab = new HashMap(){{
            put("a", a);
            put("b", b);
        }};
        final Map b_ab = new HashMap(){{
            put("b", b);
            put("ab", ab);
        }};
        List json = new ArrayList() {{
            add(a);
            add(b);
            add(b_ab);
        }};
        assertThat(parse(json).read("$..['a']", List.class)).containsExactly("aa", a, "aa");
    }

    @Test
    public void scan_for_property_path() {
        final Map a = new HashMap(){{
            put("a", "aa");
        }};
        final Map x = new HashMap(){{
            put("x", "xx");
        }};
        final Map y = new HashMap(){{
            put("a", x);
        }};
        final Map z = new HashMap(){{
            put("z", y);
        }};
        List json = new ArrayList() {{
            add(a);
            add(x);
            add(y);
            add(z);
        }};
        assertThat(parse(json).read("$..['a'].x", List.class)).containsExactly("xx", "xx");
    }

    @Test
    public void scan_for_property_path_missing_required_property() {
        final Map a = new HashMap(){{
            put("a", "aa");
        }};
        final Map x = new HashMap(){{
            put("x", "xx");
        }};
        final Map y = new HashMap(){{
            put("a", x);
        }};
        final Map z = new HashMap(){{
            put("z", y);
        }};
        List json = new ArrayList() {{
            add(a);
            add(x);
            add(y);
            add(z);
        }};
        assertThat(using(JSON_SMART_CONFIGURATION.addOptions(Option.REQUIRE_PROPERTIES)).parse(json).read("$..['a'].x", List.class)).containsExactly("xx", "xx");
    }


    @Test
    public void scans_can_be_filtered() {

        final Map brown = singletonMap("val", "brown");
        final Map white = singletonMap("val", "white");

        final Map cow = new HashMap(){{
            put("mammal", true);
            put("color", brown);
        }};
        final Map dog = new HashMap(){{
            put("mammal", true);
            put("color", white);
        }};
        final Map frog = new HashMap(){{
            put("mammal", false);
        }};
        List animals = new ArrayList() {{
            add(cow);
            add(dog);
            add(frog);
        }};
        assertThat(using(JSON_SMART_CONFIGURATION.addOptions(Option.REQUIRE_PROPERTIES)).parse(animals).read("$..[?(@.mammal == true)].color", List.class)).containsExactly(brown, white);
    }

    @Test
    public void scan_with_a_function_filter() {
        List result = JsonPath.parse(JSON_DOCUMENT).read("$..*[?(@.length() > 5)]");
        assertThat(result).hasSize(1);
    }

    @Test
    public void deepScanPathDefault() {
        executeScanPath();
    }

    @Test
    public void deepScanPathRequireProperties() {
        executeScanPath(Option.REQUIRE_PROPERTIES);
    }

    private void executeScanPath(Option... options) {
        String json = "{'index': 'index', 'data': {'array': [{ 'object1': { 'name': 'robert'} }]}}";
        Map<String, Object> expected = new HashMap<String, Object>() {{
            put("object1", new HashMap<String, String>() {{
                put("name", "robert");
            }});
        }};

        Configuration configuration = Configuration
                .builder()
                .options(options)
                .build();

        List<Map<String, Object>> result = JsonPath
                .using(configuration)
                .parse(json)
                .read("$..array[0]");
        assertThat(result.get(0)).isEqualTo(expected);
    }
}
