package com.learn.testing;

/*
 * STYLE 4 — @SpringBootTest (full context)
 * =====================================================================
 *
 * GOAL
 *   Boot the entire app. Use a real TodoService (no mocks). Use TestRestTemplate
 *   or MockMvc to hit real endpoints.
 *
 * WHAT TO TYPE
 *
 *   @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
 *   class TodoControllerIntegrationTest {
 *
 *       @Autowired TestRestTemplate restTemplate;
 *
 *       @Test
 *       void createThenGetWorksEndToEnd() {
 *           // Create
 *           ResponseEntity<Todo> created = restTemplate.postForEntity(
 *               "/api/todos",
 *               new TodoController.CreateRequest("integration test"),
 *               Todo.class);
 *
 *           assertThat(created.getStatusCode().is2xxSuccessful()).isTrue();
 *           assertThat(created.getBody().title()).isEqualTo("integration test");
 *
 *           long id = created.getBody().id();
 *
 *           // Get
 *           Todo got = restTemplate.getForObject("/api/todos/" + id, Todo.class);
 *           assertThat(got.id()).isEqualTo(id);
 *           assertThat(got.done()).isFalse();
 *
 *           // Complete
 *           Todo done = restTemplate.postForObject(
 *               "/api/todos/" + id + "/complete", null, Todo.class);
 *           assertThat(done.done()).isTrue();
 *       }
 *   }
 *
 *   Imports:
 *      import org.junit.jupiter.api.Test;
 *      import org.springframework.beans.factory.annotation.Autowired;
 *      import org.springframework.boot.test.context.SpringBootTest;
 *      import org.springframework.boot.test.web.client.TestRestTemplate;
 *      import org.springframework.http.ResponseEntity;
 *      import static org.assertj.core.api.Assertions.assertThat;
 *
 * WHEN TO USE @SpringBootTest
 *   - True end-to-end integration tests (controller → service → repo → DB).
 *   - Smoke tests that check "everything wires up correctly".
 *   - Performance/load tests inside the JVM.
 *
 *   Don't use it for things @WebMvcTest could cover — slice tests are
 *   3-5x faster and isolate failures better.
 *
 * NOTE
 *   This test will start the rewards app's other beans too because
 *   @SpringBootTest defaults to scanning from the project's main
 *   @SpringBootApplication. If that's a problem, narrow with
 *   @SpringBootTest(classes = TodoController.class) plus a tiny
 *   @TestConfiguration.
 * =====================================================================
 */
class TodoControllerIntegrationTest {
    // TODO: type the @SpringBootTest class as shown above.
}
