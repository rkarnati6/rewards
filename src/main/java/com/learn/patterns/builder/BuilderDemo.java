package com.learn.patterns.builder;

public class BuilderDemo {
    public static void main(String[] args) {
        Pizza p = new Pizza.Builder()
                .size("large")
                .crust("thin")
                .addTopping("mushrooms")
                .addTopping("olives")
                .build();
        System.out.println(p);
    }
}
