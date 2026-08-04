package com.learn.spring.di;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

/*
 * TEST 2A — Mockito unit test for NotificationService
 * =====================================================================
 *
 * GOAL
 *   Test NotificationService in isolation. Replace its Notifier
 *   collaborator with a Mockito mock, then VERIFY the right call was
 *   made on the mock. No Spring needed.
 *
 * WHAT TO TYPE
 *   1. Class-level annotation:
 *        @ExtendWith(MockitoExtension.class)
 *      Imports:
 *        import org.junit.jupiter.api.extension.ExtendWith;
 *        import org.mockito.junit.jupiter.MockitoExtension;
 *
 *      What this does: Mockito creates the @Mock fields automatically
 *      before each test, and validates strict-stubbing (catches
 *      unused mock setups).
 *
 *   2. Two fields:
 *        @Mock
 *        Notifier notifier;
 *
 *        @InjectMocks
 *        NotificationService service;
 *      Imports:
 *        import org.mockito.Mock;
 *        import org.mockito.InjectMocks;
 *
 *      @Mock         → creates a Mockito mock of Notifier.
 *      @InjectMocks  → creates a real NotificationService and injects
 *                      mocks into it via constructor (or setter/field).
 *
 *   3. ONE @Test method:
 *
 *        @Test
 *        void notifyUser_callsNotifierWithSameMessage() {
 *            service.notifyUser("hello world");
 *
 *            verify(notifier).send("hello world");
 *        }
 *      Imports:
 *        import org.junit.jupiter.api.Test;
 *        import static org.mockito.Mockito.verify;
 *
 * WHY MOCKITO HERE
 *   - We don't care about Notifier's actual behavior — we care that
 *     NotificationService DELEGATES to it. `verify()` proves the
 *     correct interaction happened.
 *   - No Spring → very fast. ~50 ms vs ~2 seconds for a Spring test.
 *
 * BREAK IT
 *   - In NotificationService, change `notifier.send(msg)` to
 *     `notifier.send("oops")`. The verify() fails because the captured
 *     argument doesn't match. This is exactly what `verify()` catches
 *     that a plain "did it run?" check would miss.
 *
 *   - Add a SECOND verify() with the wrong arg, e.g.
 *     `verify(notifier).send("nope")`. Test fails — Mockito tells you
 *     the mock didn't receive that call.
 * =====================================================================
 */
@ExtendWith(MockitoExtension.class)
class NotificationServiceMockitoTest {

    // TODO:
    //   1. Add @ExtendWith(MockitoExtension.class) at the class level.
    //   2. Add @Mock Notifier and @InjectMocks NotificationService fields.
    //   3. Write the @Test method that calls service.notifyUser(...) and verifies.

    @Mock
    Notifier notifier;

    @InjectMocks
    NotificationService service;

    @Test
    void notifyUser_callsNotifierWithSameMessage() {
        service.notifyUser("hello world");

        verify(notifier).send("hello world");
    }
}
