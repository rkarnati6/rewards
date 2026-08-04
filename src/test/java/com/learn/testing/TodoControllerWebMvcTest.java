package com.learn.testing;

/*
 * STYLE 3 — @WebMvcTest (web slice)
 * =====================================================================
 *
 * GOAL
 *   Test the controller through MockMvc — exercises routing, JSON
 *   binding, request mapping. The service is a @MockBean so the slice
 *   is fast.
 *
 * WHAT TO TYPE
 *
 *   @WebMvcTest(TodoController.class)
 *   class TodoControllerWebMvcTest {
 *
 *       @Autowired MockMvc mvc;
 *       @MockBean TodoService service;
 *
 *       @Test
 *       void postCreatesTodo() throws Exception {
 *           when(service.create("write report"))
 *               .thenReturn(new Todo(1L, "write report", false));
 *
 *           mvc.perform(post("/api/todos")
 *                   .contentType(MediaType.APPLICATION_JSON)
 *                   .content("{\"title\":\"write report\"}"))
 *              .andExpect(status().isOk())
 *              .andExpect(jsonPath("$.id").value(1))
 *              .andExpect(jsonPath("$.title").value("write report"))
 *              .andExpect(jsonPath("$.done").value(false));
 *       }
 *
 *       @Test
 *       void getMissingReturns404() throws Exception {
 *           when(service.find(999L)).thenThrow(new TodoNotFoundException(999L));
 *
 *           mvc.perform(get("/api/todos/999"))
 *              .andExpect(status().isNotFound());
 *       }
 *   }
 *
 *   Imports:
 *      import org.junit.jupiter.api.Test;
 *      import org.springframework.beans.factory.annotation.Autowired;
 *      import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
 *      import org.springframework.boot.test.mock.mockito.MockBean;
 *      import org.springframework.http.MediaType;
 *      import org.springframework.test.web.servlet.MockMvc;
 *      import static org.mockito.Mockito.when;
 *      import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
 *      import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
 *
 * WHAT @WebMvcTest LOADS
 *   Only:
 *     - @Controller / @RestController
 *     - @ControllerAdvice
 *     - @JsonComponent
 *     - WebMvcConfigurer, HandlerMethodArgumentResolver
 *
 *   It does NOT load @Service, @Repository, @Component beans. That's
 *   why we @MockBean the service — Spring substitutes a Mockito mock
 *   into the context.
 *
 * BREAK IT
 *   - Remove @MockBean → context fails to start because the controller
 *     can't autowire TodoService.
 *   - Wrong path mapping → 404 in the test.
 * =====================================================================
 */
class TodoControllerWebMvcTest {
    // TODO: type the @WebMvcTest class with two test methods.
}
