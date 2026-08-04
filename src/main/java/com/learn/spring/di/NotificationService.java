package com.learn.spring.di;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/*
 * EXERCISE 2 — Constructor Dependency Injection (continued)
 * =====================================================================
 *
 * GOAL
 *   Inject Notifier into this class via the CONSTRUCTOR (not a field).
 *
 * WHAT TO TYPE
 *   1. Add @Component above the class.
 *
 *   2. Add a field:
 *        private final Notifier notifier;
 *
 *   3. Add a single constructor that accepts Notifier and assigns it:
 *        public NotificationService(Notifier notifier) {
 *            this.notifier = notifier;
 *        }
 *      Note: since Spring 4.3, single-constructor classes do NOT need
 *      @Autowired. Spring auto-wires the only constructor.
 *
 *   4. Implement notifyUser(String msg) to call:
 *        notifier.send(msg);
 *
 * WHY CONSTRUCTOR INJECTION (not field injection)
 *   - Field can be `final` → guaranteed initialized.
 *   - Class is testable WITHOUT Spring:  new NotificationService(mockNotifier).
 *   - Circular deps fail fast at startup, not later as NPEs.
 *   - The constructor's signature DOCUMENTS what the class needs.
 *
 * VERIFY
 *   Run ConstructorDiApp. Output:
 *     [Notifier] hello world
 *
 * BREAK IT
 *   - Comment out @Component → NoSuchBeanDefinitionException.
 *   - Add a SECOND constructor that takes no args → Spring no longer
 *     auto-picks; you'd need @Autowired on the one to use.
 * =====================================================================
 */
@Component
public class NotificationService {

    @Autowired
    private  Notifier notifier;


    public NotificationService(Notifier notifier){
        this.notifier = notifier;
    }

    public void notifyUser(String msg) {
        notifier.send(msg);
    }
}
