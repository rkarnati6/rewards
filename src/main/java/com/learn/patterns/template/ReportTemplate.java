package com.learn.patterns.template;

/*
 * TEMPLATE METHOD pattern — define the skeleton of an algorithm in a
 * superclass; let subclasses fill in specific steps.
 *
 * This abstract class is COMPLETE. The skeleton is the generate()
 * method below, which orchestrates header → body → footer. Subclasses
 * (PdfReport, HtmlReport) override the three abstract steps.
 *
 * Spring's JdbcTemplate, RestTemplate, JmsTemplate all use this.
 */
public abstract class ReportTemplate {

    public final String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append(header()).append("\n");
        sb.append(body()).append("\n");
        sb.append(footer());
        return sb.toString();
    }

    protected abstract String header();
    protected abstract String body();
    protected abstract String footer();
}
