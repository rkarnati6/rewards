package com.learn.spring.config;

/*
 * TEST 4A — Mockito test for Caller
 * =====================================================================
 *
 * GOAL
 *   Verify that Caller.makeRequest() invokes httpClient.get("/data").
 *   We mock HttpClient — we don't need a real one or its construction
 *   to test Caller's behavior.
 *
 * WHAT TO TYPE
 *   1. Class-level: @ExtendWith(MockitoExtension.class)
 *
 *   2. Two fields:
 *        @Mock
 *        HttpClient httpClient;
 *
 *        @InjectMocks
 *        Caller caller;
 *
 *      Mockito sees one constructor on Caller (after you implement it),
 *      sees the @Mock matches the parameter type, and injects.
 *
 *   3. ONE @Test method:
 *
 *        @Test
 *        void makeRequest_callsClientWithDataPath() {
 *            when(httpClient.get("/data")).thenReturn("GET https://api.example.com/data");
 *
 *            caller.makeRequest();
 *
 *            verify(httpClient).get("/data");
 *        }
 *      Imports:
 *        import static org.mockito.Mockito.when;
 *        import static org.mockito.Mockito.verify;
 *
 * WHY THIS MATTERS
 *   - Caller's contract is "ask the client for /data".
 *   - You don't care about HttpClient's construction or actual behavior
 *     here — that's HttpClient's own test.
 *   - This test stays green even if AppConfig is broken (it doesn't
 *     load Spring at all).
 *
 * BREAK IT
 *   - Change `client.get("/data")` to `client.get("/wrong-path")` in
 *     Caller.makeRequest. The verify() fails — Mockito tells you the
 *     captured argument was "/wrong-path" but you wanted "/data".
 * =====================================================================
 */
class CallerMockitoTest {

    // TODO: @ExtendWith, @Mock HttpClient, @InjectMocks Caller, @Test method.
}
