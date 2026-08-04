package com.learn.patterns.adapter;

public class AdapterDemo {
    public static void main(String[] args) {
        // Modern code uses the modern interface, unaware of the legacy class.
        JsonPrinter printer = new JsonToXmlAdapter(new LegacyXmlPrinter());
        printer.printJson("{\"name\": \"Alice\"}");
    }
}
