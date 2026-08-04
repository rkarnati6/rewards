package com.learn.spring.config;

/*
 * TEST 4B — Spring test for AppConfig's @Bean registration
 * =====================================================================
 *
 * GOAL
 *   Verify that AppConfig actually registers HttpClient as a Spring
 *   bean, AND that it's been constructed with the expected base URL.
 *
 * WHAT TO TYPE
 *   1. Class-level: @SpringJUnitConfig(BeanMethodsApp.class)
 *
 *   2. @Autowired field:
 *        @Autowired
 *        HttpClient httpClient;
 *
 *      If AppConfig's @Bean method works, Spring will find this bean
 *      and inject it. If @Bean is missing, this test fails at startup.
 *
 *   3. A @Test method:
 *
 *        @Test
 *        void httpClient_isRegisteredAsBean_andConfigured() {
 *            assertThat(httpClient).isNotNull();
 *            assertThat(httpClient.get("/ping"))
 *                .isEqualTo("GET https://api.example.com/ping");
 *        }
 *
 *      That assertion proves TWO things at once:
 *        a) The bean was registered (otherwise injection fails).
 *        b) It was constructed with baseUrl = "https://api.example.com"
 *           (otherwise the path concatenation gives a different string).
 *
 *   BONUS — assert there's exactly ONE HttpClient bean in the context:
 *
 *        @Autowired
 *        ApplicationContext ctx;
 *
 *        @Test
 *        void onlyOneHttpClientBeanIsRegistered() {
 *            assertThat(ctx.getBeansOfType(HttpClient.class)).hasSize(1);
 *        }
 *      Import:
 *        import org.springframework.context.ApplicationContext;
 *
 * WHY THIS MATTERS
 *   - Catches @Bean-method bugs the Mockito test never sees.
 *   - Validates not just "is the bean there?" but "is it constructed
 *     correctly?".
 *
 * BREAK IT
 *   - Remove @Bean from AppConfig.httpClient() →
 *     test fails at startup with NoSuchBeanDefinitionException.
 *   - Change the URL in AppConfig to "https://wrong.example.com" →
 *     the assertion fails with a useful AssertJ diff.
 * =====================================================================
 */
class AppConfigSpringTest {

    // TODO: @SpringJUnitConfig at class level, @Autowired HttpClient field,
    //       and a @Test method that verifies the bean exists and is configured.
}
