package com.learn.patterns.adapter;

/*
 * "Legacy" class we don't own and can't modify. It only knows how to
 * accept XML strings.
 */
public class LegacyXmlPrinter {
    public void printXml(String xml) {
        System.out.println("[Legacy XML printer] " + xml);
    }
}
