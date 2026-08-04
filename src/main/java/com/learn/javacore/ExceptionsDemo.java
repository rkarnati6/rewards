package com.learn.javacore;

import java.io.IOException;
import java.io.StringReader;
import java.io.BufferedReader;
import java.sql.SQLException;

/*
 * EXERCISE 9.3 — Exceptions: checked vs unchecked, try-with-resources, multi-catch
 * =====================================================================
 *
 * GOAL
 *   Practice three idioms.
 *
 * WHAT TO TYPE
 *
 *   1. Checked exception — must declare or handle:
 *      private static String firstLine() throws IOException {
 *          try (BufferedReader r = new BufferedReader(new StringReader("hello\nworld"))) {
 *              return r.readLine();
 *          }
 *          // try-with-resources auto-closes the reader. No `finally` needed.
 *      }
 *
 *   2. Multi-catch:
 *      private static void multi() {
 *          try {
 *              if (Math.random() > 0.5) throw new IOException("io");
 *              throw new SQLException("sql");
 *          } catch (IOException | SQLException e) {
 *              System.out.println("Caught: " + e.getClass().getSimpleName() + " - " + e.getMessage());
 *          }
 *      }
 *
 *   3. Unchecked propagation:
 *      private static void runtime() {
 *          throw new IllegalStateException("oops");
 *      }
 *
 *   In main():
 *      try { System.out.println("First line: " + firstLine()); }
 *      catch (IOException e) { System.out.println("IO: " + e.getMessage()); }
 *      multi();
 *      try { runtime(); }
 *      catch (IllegalStateException e) { System.out.println("Runtime: " + e.getMessage()); }
 *
 * KEY POINTS
 *   - Checked extend Exception (not RuntimeException) — compiler enforces
 *     handling.
 *   - Unchecked extend RuntimeException — no enforcement.
 *   - try-with-resources requires AutoCloseable; closes in reverse order;
 *     suppressed exceptions captured (not lost).
 *   - Multi-catch (Java 7+) lets you handle multiple exception types
 *     with one block. Cleaner than three separate catches with the
 *     same body.
 * =====================================================================
 */
public class ExceptionsDemo {

    // TODO: implement firstLine(), multi(), runtime(), and main()
    //       per the comment block.

    public static void main(String[] args) {
        // TODO
    }
}
