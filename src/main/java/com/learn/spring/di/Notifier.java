package com.learn.spring.di;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/*
 * EXERCISE 2 — Constructor Dependency Injection
 * =====================================================================
 *
 * GOAL
 *   Make this class a Spring bean so it can be injected into another bean.
 *
 * WHAT TO TYPE
 *   1. Above the class, add:
 *        @Component
 *      Import:
 *        import org.springframework.stereotype.Component;
 *
 *   2. Implement send(String msg) to print:
 *        [Notifier] hello world
 *      (where "hello world" is whatever msg was passed in)
 * =====================================================================
 */
@Component
public class Notifier {
    @Autowired
    private NotificationService notificationService;


    public void send(String msg) {

        System.out.println("[Notifier] " + msg);
    }

    
}
