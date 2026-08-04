package com.learn.testing;

/*
 * STYLE 1 — Pure JUnit + AssertJ, no Spring, no Mockito
 * =====================================================================
 *
 * GOAL
 *   The cheapest, fastest test. Just `new TodoService()` and exercise
 *   the logic.
 *
 * WHAT TO TYPE
 *
 *   class TodoServicePureUnitTest {
 *       TodoService service = new TodoService();   // direct construction
 *
 *       @Test
 *       void create_returnsTodoWithId() {
 *           Todo t = service.create("buy milk");
 *           assertThat(t.id()).isEqualTo(1L);
 *           assertThat(t.title()).isEqualTo("buy milk");
 *           assertThat(t.done()).isFalse();
 *       }
 *
 *       @Test
 *       void complete_marksTodoDone() {
 *           Todo t = service.create("write tests");
 *           Todo done = service.complete(t.id());
 *           assertThat(done.done()).isTrue();
 *       }
 *
 *       @Test
 *       void find_throwsWhenMissing() {
 *           assertThatThrownBy(() -> service.find(999L))
 *               .isInstanceOf(TodoNotFoundException.class);
 *       }
 *   }
 *
 *   Imports:
 *      import org.junit.jupiter.api.Test;
 *      import static org.assertj.core.api.Assertions.assertThat;
 *      import static org.assertj.core.api.Assertions.assertThatThrownBy;
 *
 * WHY THIS STYLE
 *   - Fastest possible test. No Spring overhead, no Mockito proxy.
 *   - If TodoService had no Spring dependencies (no @Autowired,
 *     nothing that requires a context), this kind of test should be
 *     the bulk of your suite.
 * =====================================================================
 */
class TodoServicePureUnitTest {
    // TODO: write the three tests as shown above.
}
