package com.learn.spring.config;

/*
 * EXERCISE 4 — @Configuration and @Bean
 * =====================================================================
 * This class is a "third-party" POJO. Pretend you don't own its source.
 *
 * **DO NOT** add @Component to it. The whole point of @Bean methods
 * is to register classes you can't (or don't want to) annotate yourself.
 *
 * WHAT TO TYPE
 *   1. Implement get(String url) to return:
 *        "GET " + url
 *
 * That's it for this file — registration happens in AppConfig.
 * =====================================================================
 */
public class HttpClient {

    private final String baseUrl;

    public HttpClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String get(String path) {
        // TODO: return "GET " + baseUrl + path
        return "GET " + baseUrl + path;
    }
}
