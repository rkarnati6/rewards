package com.learn.rest;

/*
 * Already complete. Used for PATCH — every field is optional (no
 * @NotBlank etc.) since we only update the fields the client provides.
 */
public record UpdateWidgetRequest(String name, Integer price, String status) {}
