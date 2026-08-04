package com.learn.rest;

/* Already complete. */
public class WidgetNotFoundException extends RuntimeException {
    public WidgetNotFoundException(long id) {
        super("Widget not found: " + id);
    }
}
