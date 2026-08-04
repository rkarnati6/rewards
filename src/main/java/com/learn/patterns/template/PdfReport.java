package com.learn.patterns.template;

/*
 * EXERCISE 11.2 — Template Method subclass
 *
 * WHAT TO TYPE
 *   - header() returns "[PDF] === Report Header ==="
 *   - body()   returns "[PDF] body content"
 *   - footer() returns "[PDF] === Footer ==="
 */
public class PdfReport extends ReportTemplate {
    @Override protected String header() { return null; /* TODO */ }
    @Override protected String body()   { return null; /* TODO */ }
    @Override protected String footer() { return null; /* TODO */ }
}
