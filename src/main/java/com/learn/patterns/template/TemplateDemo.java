package com.learn.patterns.template;

public class TemplateDemo {
    public static void main(String[] args) {
        System.out.println("--- PDF ---");
        System.out.println(new PdfReport().generate());
        System.out.println();
        System.out.println("--- HTML ---");
        System.out.println(new HtmlReport().generate());
    }
}
