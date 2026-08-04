package com.learn.modernjava.records;

/*
 * EXERCISE 10.3 — Records (Java 16+)
 * =====================================================================
 *
 * GOAL
 *   Convert the verbose CustomerOldStyle below into a record. Compare
 *   line counts and feature parity.
 *
 * WHAT TO TYPE
 *
 *   Just below CustomerOldStyle, declare:
 *
 *       public record CustomerNewStyle(long id, String name, String email) { }
 *
 *   That ONE line gives you:
 *     - canonical constructor accepting (id, name, email)
 *     - id(), name(), email() accessor methods (note: NOT getId/getName)
 *     - equals(), hashCode(), toString() — auto-generated and correct
 *     - toString() prints "CustomerNewStyle[id=1, name=Alice, email=...]"
 *
 *   Then in main(), demonstrate equality:
 *
 *      CustomerOldStyle old1 = new CustomerOldStyle(1, "Alice", "a@x.com");
 *      CustomerOldStyle old2 = new CustomerOldStyle(1, "Alice", "a@x.com");
 *      System.out.println("OldStyle equals: " + old1.equals(old2));   // false (Object.equals — reference)
 *
 *      CustomerNewStyle rec1 = new CustomerNewStyle(1, "Alice", "a@x.com");
 *      CustomerNewStyle rec2 = new CustomerNewStyle(1, "Alice", "a@x.com");
 *      System.out.println("Record equals:   " + rec1.equals(rec2));   // true (record value-based)
 *
 *      System.out.println("Record toString: " + rec1);
 *
 *   To add validation, use a "compact constructor":
 *
 *      public record CustomerNewStyle(long id, String name, String email) {
 *          public CustomerNewStyle {
 *              if (name == null || name.isBlank())
 *                  throw new IllegalArgumentException("name required");
 *          }
 *      }
 *
 * INTERVIEW SOUNDBITE
 *   "Records make DTOs immutable, terse, and value-equal by default —
 *   they removed about 80% of the Lombok @Value boilerplate I used to
 *   write."
 * =====================================================================
 */
public class RecordsDemo {

    public static class CustomerOldStyle {
        private final long id;
        private final String name;
        private final String email;
        public CustomerOldStyle(long id, String name, String email) {
            this.id = id; this.name = name; this.email = email;
        }
        public long   getId()    { return id; }
        public String getName()  { return name; }
        public String getEmail() { return email; }
        // missing equals, hashCode, toString — would add ~30 more lines
    }

    // TODO: declare CustomerNewStyle as a record, then exercise both in main().

    public static void main(String[] args) {
        // TODO
    }
}
