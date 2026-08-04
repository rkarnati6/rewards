# 13 — Testing: Concepts

## What This Topic Covers
- JUnit 5 essentials
- Mockito basics (mocks, stubs, spies)
- Spring Boot test slices (`@WebMvcTest`, `@DataJpaTest`)
- TDD vs test-first vs test-after
- Testcontainers
- Test pyramid

Read time: ~25 min.

---

## 1. JUnit 5 Essentials

### Lifecycle annotations
```java
@BeforeAll  static void initAll() { ... }      // once before any test
@BeforeEach void init()           { ... }      // before each test
@Test       void testSomething()  { ... }
@AfterEach  void tearDown()        { ... }
@AfterAll   static void tearDownAll() { ... }
```

`@BeforeAll`/`@AfterAll` must be static (or use `@TestInstance(PER_CLASS)`).

### Common annotations
- `@DisplayName("Customer creation rejects invalid email")` — readable test names
- `@Nested` — group related tests; each nested class shares the parent's `@BeforeEach`
- `@ParameterizedTest` + `@ValueSource` / `@CsvSource` — same test, multiple inputs
- `@Disabled("reason")` — skip a test (always include reason)

### Assertions
JUnit's: `assertEquals`, `assertTrue`, `assertNotNull`, `assertThrows`.

**Prefer AssertJ** (included in `spring-boot-starter-test`):
```java
assertThat(list).hasSize(3).contains("a").doesNotContain("z");
assertThat(person).extracting(Person::getName).isEqualTo("Alice");
assertThat(thrownBy(() -> svc.process(null)))
    .isInstanceOf(IllegalArgumentException.class)
    .hasMessageContaining("must not be null");
```

Far more readable.

---

## 2. Mockito Basics

### `@Mock` and `@InjectMocks`
```java
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock private CustomerRepository repo;
    @Mock private NotificationService notifier;

    @InjectMocks private CustomerService service;     // real instance with mocks injected

    @Test
    void createCustomerSendsWelcomeEmail() {
        when(repo.save(any())).thenReturn(new Customer(1L, "Alice"));

        Customer c = service.create("Alice");

        verify(notifier).sendWelcomeEmail("Alice");
        assertThat(c.getId()).isEqualTo(1L);
    }
}
```

### `when()` / `thenReturn()`
Stub a method to return a specific value:
```java
when(repo.findById(42L)).thenReturn(Optional.of(customer));
when(repo.findById(99L)).thenThrow(new NotFoundException());
```

### `verify()`
Assert a method was called:
```java
verify(repo, times(1)).save(customer);
verify(repo, never()).delete(any());
verifyNoInteractions(notifier);
```

### `ArgumentCaptor`
Capture the actual argument for inspection:
```java
ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
verify(repo).save(captor.capture());
assertThat(captor.getValue().getName()).isEqualTo("Alice");
```

### `@Spy` vs `@Mock`
- `@Mock`: every method returns default values unless stubbed
- `@Spy`: wraps a real instance; delegates to real methods unless stubbed

Use `@Mock` 95% of the time. `@Spy` is rare and often a sign of bad design.

---

## 3. Spring Boot Test Slices

The narrower the slice, the faster the test.

### `@SpringBootTest`
Loads the full application context. Slowest, most realistic. Use sparingly for happy-path smoke tests.
```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class FullStackTest {
    @Autowired TestRestTemplate rest;
    // ...
}
```

### `@WebMvcTest`
Loads only the web layer — controllers, filters, message converters. NO DB, NO services.
```java
@WebMvcTest(CustomerController.class)
class ControllerTest {
    @Autowired MockMvc mvc;
    @MockBean CustomerService service;        // mock the service, controller is real

    @Test
    void getReturnsCustomer() throws Exception {
        when(service.findById(42L)).thenReturn(new CustomerDto("Alice"));
        mvc.perform(get("/api/customers/42"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.name").value("Alice"));
    }
}
```

### `@DataJpaTest`
Loads only JPA + an in-memory DB (H2 by default). NO services or controllers.
```java
@DataJpaTest
class RepoTest {
    @Autowired TestEntityManager em;
    @Autowired CustomerRepository repo;

    @Test
    void findByEmail() {
        em.persist(new Customer("alice@x.com"));
        assertThat(repo.findByEmail("alice@x.com")).isPresent();
    }
}
```

### `@DataMongoTest`
Same idea for MongoDB.

### `@JsonTest`
Tests serialization/deserialization with Jackson.

### Pick the smallest slice that proves what you need. Don't `@SpringBootTest` everything.

---

## 4. `@MockBean` vs `@Mock`

- `@Mock` (Mockito): plain mock, no Spring involvement.
- `@MockBean` (Spring): replaces the bean in the application context with a Mockito mock.

Use `@MockBean` when your test loads Spring context (e.g., `@WebMvcTest`) and you want to stub a bean that Spring would normally inject.

---

## 5. Testcontainers

Spin up real DB / Kafka / Redis as Docker containers in tests. Better than H2 for catching DB-specific issues.

```java
@SpringBootTest
@Testcontainers
class IntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
}
```

Pros: prod parity. Cons: slow startup. Use a shared singleton container (with `@Testcontainers` + `static @Container`) to amortize.

---

## 6. The Test Pyramid

```
       ╱      ╲
      ╱  E2E  ╲          ← few (slow, brittle, expensive)
     ────────────
    ╱ Integration╲       ← some (slice tests, Testcontainers)
   ────────────────
  ╱   Unit Tests   ╲     ← lots (fast, isolated, focused)
 ────────────────────
```

**Inverted pyramid** (mostly E2E) = slow CI, hard to debug failures. Good codebases have lots of unit tests, some integration, few E2E.

At Evernorth you maintain 90%+ coverage — that's heavily unit + slice tests.

---

## 7. Test Style — AAA

```java
@Test
void shouldRejectInvalidEmail() {
    // Arrange
    var request = new CreateCustomerRequest("Alice", "not-an-email");

    // Act
    var thrown = catchThrowable(() -> service.create(request));

    // Assert
    assertThat(thrown)
        .isInstanceOf(ValidationException.class)
        .hasMessageContaining("email");
}
```

Three sections: Arrange (setup) → Act (do the thing) → Assert (verify outcome).

---

## 8. What "90% Coverage" Actually Means

Coverage = % of lines/branches exercised by tests. **High coverage doesn't mean good tests** — you can hit 100% with tests that assert nothing.

Senior signal:
- Distinguish line vs **mutation coverage** (Pitest) — measures whether tests would CATCH bugs
- 90% line coverage is good; 80% mutation coverage is great
- Cover the IMPORTANT paths (business rules, edge cases, error handling), not the trivial ones (getters/setters)

---

Move to `02-qa.md`.
