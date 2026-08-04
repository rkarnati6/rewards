package com.learn.testing;

/*
 * STYLE 2 — Mockito (no Spring)
 * =====================================================================
 *
 * For TodoService specifically, there's nothing to mock — it has no
 * collaborators (it's the in-memory store). A Mockito test of TodoService
 * isn't really useful here.
 *
 * Mockito SHINES when you're testing a class with collaborators you don't
 * want to actually invoke. Below is a sketch — pretend TodoService had a
 * downstream NotificationService dependency.
 *
 * WHAT TO TYPE
 *
 *   @ExtendWith(MockitoExtension.class)
 *   class TodoServiceMockitoTest {
 *
 *       @Mock NotificationService notifier;     // pretend this exists
 *       @InjectMocks TodoServiceWithNotifier service;  // pretend
 *
 *       @Test
 *       void completing_sendsNotification() {
 *           // service.complete(...) would internally call notifier.send(...)
 *           // Mockito's verify() asserts the call happened with the right arg.
 *           // verify(notifier).send(eq("Todo 1 completed"));
 *       }
 *   }
 *
 *   Imports:
 *      import org.junit.jupiter.api.Test;
 *      import org.junit.jupiter.api.extension.ExtendWith;
 *      import org.mockito.InjectMocks;
 *      import org.mockito.Mock;
 *      import org.mockito.junit.jupiter.MockitoExtension;
 *      import static org.mockito.Mockito.verify;
 *      import static org.mockito.ArgumentMatchers.eq;
 *
 * For this exercise, we'll just demonstrate Mockito's anyMock pattern
 * on TodoService directly:
 *
 *      @Test
 *      void smoke() {
 *          TodoService stub = mock(TodoService.class);
 *          when(stub.find(1L)).thenReturn(new Todo(1L, "stubbed", false));
 *          assertThat(stub.find(1L).title()).isEqualTo("stubbed");
 *          verify(stub).find(1L);
 *      }
 *
 *  Imports:
 *      import static org.mockito.Mockito.mock;
 *      import static org.mockito.Mockito.when;
 *
 * WHEN TO USE
 *   When the class under test calls collaborators you don't want to
 *   exercise (DB, network, expensive setup). Replace them with mocks.
 * =====================================================================
 */
class TodoServiceMockitoTest {
    // TODO: write the smoke test demonstrating mock(), when(), verify().
}
