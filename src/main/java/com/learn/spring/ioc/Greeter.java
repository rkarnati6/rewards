package com.learn.spring.ioc;

import org.springframework.stereotype.Component;

/*
 * EXERCISE 1 — Hello IoC
 * =====================================================================
 *
 * GOAL
 *   Turn this plain Java class into a Spring-managed bean (a "component").
 *
 * WHAT TO TYPE
 *   1. Above the class declaration, add:
 *        @Component
 *      You'll need this import at the top of the file:
 *        import org.springframework.stereotype.Component;
 *
 *   2. Implement hello() to return the string:
 *        "Hello from Spring!"
 *
 * WHY THIS MATTERS
 *   @Component marks the class as a Spring bean. The component scan in
 *   HelloIocApp finds it, instantiates it as a singleton, and stores it
 *   in the ApplicationContext. ctx.getBean(Greeter.class) then retrieves
 *   the same instance.
 *
 * VERIFY
 *   Run HelloIocApp. Console should print:
 *     Hello from Spring!
 *
 * BREAK IT
 *   - Comment out @Component and re-run.
 *     → NoSuchBeanDefinitionException at startup.
 *   - That exception is one you'll see often in real life.
 *     Read the message; it tells you exactly what's missing.
 * =====================================================================
 */
@Component
public class Greeter {

    public String hello() {
        // TODO: return the greeting
        return "Hello from spring";
    }
}
