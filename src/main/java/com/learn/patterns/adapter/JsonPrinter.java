package com.learn.patterns.adapter;

/*
 * Modern interface our code wants to talk to.
 */
public interface JsonPrinter {
    void printJson(String json);
}
