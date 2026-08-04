package com.learn.patterns.builder;

import java.util.ArrayList;
import java.util.List;

/*
 * EXERCISE 11.4 — Builder pattern
 * =====================================================================
 * Common when an object has many optional fields.
 *
 * WHAT TO DO
 *
 *   1. Replace the placeholder mutable fields below with PRIVATE FINAL ones:
 *        private final String size;
 *        private final String crust;
 *        private final List<String> toppings;
 *
 *   2. Make the constructor PRIVATE so clients must use the Builder:
 *
 *        private Pizza(Builder b) {
 *            this.size     = b.size;
 *            this.crust    = b.crust;
 *            this.toppings = List.copyOf(b.toppings);     // defensive copy
 *        }
 *
 *   3. toString() that summarizes:
 *        @Override public String toString() {
 *            return size + " " + crust + " pizza with toppings: " + toppings;
 *        }
 *
 *   4. Fill in the chainable Builder setters below — each assigns the
 *      field and returns this:
 *
 *        public Builder size(String size) { this.size = size; return this; }
 *        public Builder crust(String crust) { this.crust = crust; return this; }
 *        public Builder addTopping(String t) { toppings.add(t); return this; }
 *
 * USAGE (already in BuilderDemo):
 *
 *      Pizza p = new Pizza.Builder()
 *              .size("large")
 *              .crust("thin")
 *              .addTopping("mushrooms")
 *              .addTopping("olives")
 *              .build();
 *
 * WHY THIS PATTERN
 *   - Avoids the "telescoping constructor" problem.
 *   - Reads left-to-right like English at the call site.
 *   - Forces immutability on the resulting object.
 *
 *   Spring examples: UriComponentsBuilder, ResponseEntity.status().body(),
 *   StringBuilder. Lombok's @Builder generates this for you.
 * =====================================================================
 */
public class Pizza {

    // TODO: replace these with the immutable design above.
    private String size;
    private String crust;
    private List<String> toppings;

    private Pizza(Builder b) {
        // TODO: copy fields from builder (size, crust, List.copyOf(toppings))
    }

    @Override
    public String toString() {
        // TODO
        return "TODO";
    }

    public static class Builder {
        String size = "medium";
        String crust = "regular";
        List<String> toppings = new ArrayList<>();

        public Builder size(String size) {
            // TODO: assign and return this
            return this;
        }

        public Builder crust(String crust) {
            // TODO
            return this;
        }

        public Builder addTopping(String topping) {
            // TODO
            return this;
        }

        public Pizza build() {
            return new Pizza(this);
        }
    }
}
