package com.learn.spring.boot.properties;

/*
 * EXERCISE 7 — @ConfigurationProperties (typed config)
 * =====================================================================
 *
 * GOAL
 *   Bind a group of related properties (email.host, email.port,
 *   email.from) to a single typed Java object.
 *
 * WHAT TO TYPE
 *   This is a Java RECORD. Records are perfect for @ConfigurationProperties
 *   because they're immutable, have a canonical constructor, and Spring
 *   Boot supports binding to record components automatically.
 *
 *   1. Convert the class declaration to a record with three components:
 *
 *        public record EmailSettings(String host, int port, String from) { }
 *
 *      Note: a record auto-generates the constructor, accessors
 *      (host(), port(), from()), equals, hashCode, toString.
 *
 *   2. Above the record, add the @ConfigurationProperties annotation:
 *
 *        @ConfigurationProperties(prefix = "email")
 *        public record EmailSettings(String host, int port, String from) { }
 *
 *      Import: import org.springframework.boot.context.properties.ConfigurationProperties;
 *
 *   3. Activation happens in PropertiesApp (already complete), via:
 *        @EnableConfigurationProperties(EmailSettings.class)
 *
 * WHY @ConfigurationProperties OVER @Value
 *   - One typed object instead of many scattered @Value injections.
 *   - Type-safe — Spring binds string "587" to the int port at startup;
 *     a malformed value fails fast with a clear error.
 *   - Refactor-friendly — IDE rename works.
 *   - Composes — nested objects, lists, maps all bind cleanly.
 *
 * NOTES ON BINDING NAMES
 *   The prefix "email" + the record component "host" → property "email.host".
 *   Kebab-case keys (email.smtp-host) bind to camelCase fields (smtpHost).
 * =====================================================================
 */
public class EmailSettings {

    // TODO: convert to a record with @ConfigurationProperties(prefix = "email").
    //       Components: String host, int port, String from.

    // Placeholder so the file compiles before you do the conversion:
    public String host()  { return null; }
    public int    port()  { return -1; }
    public String from()  { return null; }
}
