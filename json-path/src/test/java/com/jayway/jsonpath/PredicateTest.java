package com.jayway.jsonpath;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.jayway.jsonpath.JsonPath.using;
import static org.assertj.core.api.Assertions.assertThat;

public class PredicateTest extends BaseTest {

    private static ReadContext reader = using(GSON_CONFIGURATION).parse(JSON_DOCUMENT);

    @Test
    public void predicates_filters_can_be_applied() {
        Predicate booksWithISBN = new Predicate() {
            @Override
            public boolean apply(PredicateContext ctx) {
                return ctx.item(Map.class).containsKey("isbn");
            }
        };

        assertThat(reader.read("$.store.book[?].isbn", List.class, booksWithISBN)).containsOnly("0-395-19395-8", "0-553-21311-3");
    }

    @Test
    void readsUseTheSuppliedPredicateEvenWhenDescriptionsMatch() {
        DocumentContext orders = JsonPath.parse("[{\"id\":1},{\"id\":2}]");

        assertThat(orders.read("$[?].id", List.class, new OrderById(1))).containsExactly(1);
        assertThat(orders.read("$[?].id", List.class, new OrderById(2))).containsExactly(2);
    }

    @Test
    void updatesDoNotReuseAPreviousReadsPredicate() {
        DocumentContext orders = JsonPath.parse("[{\"id\":1,\"paid\":false},{\"id\":2,\"paid\":false}]");
        orders.read("$[?].paid", new OrderById(1));

        orders.set("$[?].paid", true, new OrderById(2));

        assertThat(orders.read("$[*].paid", List.class)).containsExactly(false, true);
    }

    private static class OrderById implements Predicate {
        private final int id;

        OrderById(int id) {
            this.id = id;
        }

        @Override
        public boolean apply(PredicateContext ctx) {
            return Integer.valueOf(id).equals(ctx.item(Map.class).get("id"));
        }

        @Override
        public String toString() {
            return "order by id";
        }
    }
}
