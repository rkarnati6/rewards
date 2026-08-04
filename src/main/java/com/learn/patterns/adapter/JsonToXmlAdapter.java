package com.learn.patterns.adapter;

/*
 * EXERCISE 11.3 — Adapter pattern
 * =====================================================================
 * Adapt the LegacyXmlPrinter to the JsonPrinter interface so calling
 * code can use the modern API even though the underlying tool is legacy.
 *
 * WHAT TO TYPE
 *   1. Implement JsonPrinter.
 *   2. Constructor takes a LegacyXmlPrinter and stores it as a field.
 *   3. printJson(String json) wraps the json in a fake XML envelope and
 *      calls legacy.printXml(...):
 *
 *        public void printJson(String json) {
 *            String xml = "<json><![CDATA[" + json + "]]></json>";
 *            legacy.printXml(xml);
 *        }
 *
 * WHY THIS PATTERN
 *   You can't change LegacyXmlPrinter (third-party, vendor lib, etc.).
 *   But your code wants to interact via JsonPrinter. The adapter sits
 *   between them.
 *
 *   Spring example: HandlerAdapter adapts various controller styles
 *   (annotated, HttpRequestHandler, Servlet) to a common interface.
 * =====================================================================
 */
public class JsonToXmlAdapter implements JsonPrinter {

    public JsonToXmlAdapter(LegacyXmlPrinter legacy) {
        // TODO: store the legacy printer
    }

    @Override
    public void printJson(String json) {
        // TODO: wrap json in <json><![CDATA[...]]></json> and call legacy.printXml(...)
    }
}
