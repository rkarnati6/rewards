package com.learn.modernjava.patternmatch;

/*
 * EXERCISE 10.4 — Sealed classes + Pattern matching for switch
 * =====================================================================
 *
 * Both features (sealed Java 17, pattern-matching switch standard in Java 21)
 * compose beautifully. The compiler knows the closed set of subclasses
 * via `permits`, and your switch is exhaustive without a default.
 *
 * WHAT TO TYPE
 *
 *   1. Convert Shape to a sealed interface:
 *
 *        public sealed interface Shape permits Circle, Square, Rectangle {}
 *
 *   2. Convert Circle, Square, Rectangle to records that implement Shape:
 *
 *        public record Circle(double radius) implements Shape {}
 *        public record Square(double side) implements Shape {}
 *        public record Rectangle(double width, double height) implements Shape {}
 *
 *   3. Implement area(Shape s) using pattern-matching switch:
 *
 *        public static double area(Shape s) {
 *            return switch (s) {
 *                case Circle c    -> Math.PI * c.radius() * c.radius();
 *                case Square sq   -> sq.side() * sq.side();
 *                case Rectangle r -> r.width() * r.height();
 *            };
 *        }
 *
 *   The switch needs no default branch — the compiler verifies the
 *   sealed hierarchy is fully covered. Add a fourth Shape permit
 *   without updating the switch → compile error.
 *
 *   4. In main(), test all three:
 *
 *        System.out.println("Circle area: "    + area(new Circle(5)));
 *        System.out.println("Square area: "    + area(new Square(4)));
 *        System.out.println("Rectangle area: " + area(new Rectangle(3, 4)));
 *
 * BREAK IT
 *   - Add a fourth shape (e.g., `Triangle`) to the permits list and
 *     don't add a case to the switch → compile error: "the switch
 *     expression does not cover all possible input values."
 * =====================================================================
 */
public class PatternMatchDemo {

    // TODO: declare sealed Shape, three records, area(), main().

    public static void main(String[] args) {
        // TODO
    }
}
