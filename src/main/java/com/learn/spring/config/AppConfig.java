package com.learn.spring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * EXERCISE 4 — @Configuration and @Bean
 * =====================================================================
 *
 * GOAL
 *   Register HttpClient as a Spring bean WITHOUT modifying HttpClient.
 *   You'll use a @Bean method on a @Configuration class.
 *
 * WHAT TO TYPE
 *   1. Above the class, add:
 *        @Configuration
 *      Import:
 *        import org.springframework.context.annotation.Configuration;
 *
 *   2. Add a @Bean method that constructs and returns an HttpClient:
 *
 *        @Bean
 *        public HttpClient httpClient() {
 *            return new HttpClient("https://api.example.com");
 *        }
 *
 *      Import:
 *        import org.springframework.context.annotation.Bean;
 *
 * WHY THIS MATTERS
 *   This is the canonical way to register beans you don't own:
 *     - DataSource (from JDBC driver libs)
 *     - RestTemplate / WebClient
 *     - ObjectMapper (Jackson)
 *     - Custom-configured library clients (Kafka, Redis, etc.)
 *   Spring Boot's auto-configuration is built almost entirely from
 *   @Bean methods inside @Configuration classes.
 *
 * NOTES
 *   - The bean's name is the method name → "httpClient".
 *   - Spring proxies @Configuration classes (CGLIB), so calling one
 *     @Bean method from another inside this class returns the SAME
 *     singleton instance, not a new one.
 *
 * BREAK IT
 *   - Remove @Bean from the method → it becomes a regular Java method
 *     that gets called every time. Caller can't autowire HttpClient
 *     because no bean is registered → NoSuchBeanDefinitionException.
 * =====================================================================
 */
@Configuration
public class AppConfig {

    // TODO: add @Bean method that returns new HttpClient("https://api.example.com")
    @Bean
    public HttpClient getHttpClient(){
        return new HttpClient("https://api.example.com");
    }

}
