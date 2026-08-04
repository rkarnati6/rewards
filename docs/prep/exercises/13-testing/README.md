# Topic 13 — Testing: Hands-on

A small "todo" REST service that you test FOUR ways — pure unit, Mockito, `@WebMvcTest`, and `@SpringBootTest`. Same code, four test styles, side by side.

## Files

```
src/main/java/com/learn/testing/
├── Todo.java                      (already complete — record DTO)
├── TodoController.java            (already complete — REST controller)
├── TodoService.java               (already complete — in-memory store)
└── TodoNotFoundException.java     (already complete)

src/test/java/com/learn/testing/
├── TodoServicePureUnitTest.java   ← TODO  (no Spring, no Mockito)
├── TodoServiceMockitoTest.java    ← TODO  (Mockito, no Spring)
├── TodoControllerWebMvcTest.java  ← TODO  (@WebMvcTest, MockMvc)
└── TodoControllerIntegrationTest.java ← TODO (@SpringBootTest, full context)
```

## Style comparison (the senior insight)

| Style | Loads Spring? | Speed | Catches |
|---|---|---|---|
| Pure unit | No | <10 ms | Logic errors |
| Mockito | No | ~50 ms | Interaction errors with collaborators |
| `@WebMvcTest` | Web layer only | ~1-2 sec | Controller wiring, validation, request mapping, JSON binding |
| `@SpringBootTest` | Full app | ~3-5 sec | End-to-end integration |

The pyramid: many of the cheap ones, fewer of the expensive ones. Every Spring app should have all four kinds; the ratios shift toward unit and slice tests.

## Run all

```bash
mvn -Dtest='com.learn.testing.*' test
```

## See also

The existing `04-interview-questions.md` Section 9 covers test slices. Section 13 of cram-sheet shows what to say when asked "how do you test Spring Boot apps?"
