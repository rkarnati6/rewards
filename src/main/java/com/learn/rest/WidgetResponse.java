package com.learn.rest;

/* Already complete — response DTO mirrors the internal Widget record. */
public record WidgetResponse(long id, String name, int price, String status) {

    public static WidgetResponse from(WidgetService.Widget w) {
        return new WidgetResponse(w.id(), w.name(), w.price(), w.status());
    }
}
