package com.learn.spring.config;

import org.springframework.stereotype.Component;

/*
 * EXERCISE 4 — @Configuration and @Bean
 * =====================================================================
 *
 * GOAL
 *   Inject the HttpClient bean (registered by AppConfig) and use it.
 *
 * WHAT TO TYPE
 *   1. Add @Component above the class.
 *      Import: import org.springframework.stereotype.Component;
 *
 *   2. Add a private final HttpClient field.
 *
 *   3. Add a constructor that takes HttpClient and assigns it.
 *
 *   4. Implement makeRequest() to print:
 *        client.get("/data")
 *
 * VERIFY
 *   Run BeanMethodsApp. Output:
 *     GET https://api.example.com/data
 * =====================================================================
 */
@Component
public class Caller {

    private final HttpClient client;

    public Caller(HttpClient client) {
        this.client = client;
    }

    public void makeRequest() {
        // TODO: print the result of client.get("/data")
        System.out.println( client.get("/data"));
    }
}
