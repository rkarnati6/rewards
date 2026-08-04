package com.learn.patterns.template;

/*
 * EXERCISE 11.2 — Template Method subclass
 *
 * WHAT TO TYPE
 *   - header() returns "<html><head><title>Report</title></head>"
 *   - body()   returns "<body><h1>Report</h1></body>"
 *   - footer() returns "</html>"
 */
public class HtmlReport extends ReportTemplate {
    @Override protected String header() { return null; /* TODO */ }
    @Override protected String body()   { return null; /* TODO */ }
    @Override protected String footer() { return null; /* TODO */ }
}
