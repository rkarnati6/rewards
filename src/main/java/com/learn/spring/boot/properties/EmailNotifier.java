package com.learn.spring.boot.properties;

/*
 * EXERCISE 7 — @Value (single-value injection)
 * =====================================================================
 *
 * GOAL
 *   Demonstrate @Value("${...}") for injecting a single property value.
 *   Compare its ergonomics with @ConfigurationProperties (in EmailSettings).
 *
 * WHAT TO TYPE
 *   1. Add @Component above the class.
 *      Import: import org.springframework.stereotype.Component;
 *
 *   2. Add a @Value-annotated field that pulls in `email.from`:
 *
 *        @Value("${email.from}")
 *        private String from;
 *      Import: import org.springframework.beans.factory.annotation.Value;
 *
 *   3. Inject EmailSettings via constructor (the typed config object):
 *
 *        private final EmailSettings settings;
 *
 *        public EmailNotifier(EmailSettings settings) {
 *            this.settings = settings;
 *        }
 *
 *   4. Implement printSummary() to print BOTH styles:
 *
 *        public void printSummary() {
 *            System.out.println("[Email/@Value] from = " + from);
 *            System.out.println("[Email/@ConfigurationProperties] host="
 *                + settings.host()
 *                + "  port=" + settings.port()
 *                + "  from=" + settings.from());
 *        }
 *
 *      You'll see them produce the same `from` value but with very
 *      different code shapes.
 *
 * WHEN TO USE WHICH
 *   - @Value for one or two values, especially defaults:
 *       @Value("${app.batch-size:100}")  // 100 if missing
 *   - @ConfigurationProperties for groups (anything with 3+ keys),
 *     hierarchies, or anything you want to refactor as a unit.
 *
 * BREAK IT
 *   - Change @Value("${email.from}") → @Value("${email.fromm}") (typo).
 *     Startup fails: "Could not resolve placeholder 'email.fromm'".
 *     Add a default to make it tolerant: ${email.fromm:nobody@example.com}.
 * =====================================================================
 */
public class EmailNotifier {

    public void printSummary() {
        // TODO: print the @Value field and the @ConfigurationProperties values
    }
}
