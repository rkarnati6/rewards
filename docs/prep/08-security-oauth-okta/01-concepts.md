# 08 — Security: OAuth 2.0 / Okta / JWT: Concepts

## What This Topic Covers
- OAuth 2.0 — what it is and the four flows
- Authorization Code with PKCE (the SPA flow)
- JWT structure and validation
- ID Token vs Access Token vs Refresh Token
- Spring Security OAuth2 Resource Server
- The Okta migration story (your real Evernorth project)
- CSRF / CORS basics

Read time: ~40 min. **Your Okta migration is the centerpiece story — be ready to walk through it.**

---

## 1. OAuth 2.0 in 90 Seconds

OAuth 2.0 is an **authorization framework** — lets a user grant a third-party app limited access to their resources in another service WITHOUT sharing credentials.

Four roles:

| Role | Real-world example |
|---|---|
| **Resource Owner** | The user (Alice at Evernorth) |
| **Client** | Your app (Customer Support Portal in browser) |
| **Authorization Server** | Okta — issues tokens after auth |
| **Resource Server** | The API being called (a CSP microservice) |

The flow: Client redirects user to Authorization Server. User logs in. Server issues token to Client. Client uses token to call Resource Server.

**Key idea**: the user's password never touches your app. Your app just gets a token.

---

## 2. The Four Flows (Grant Types)

| Flow | Use case | Status |
|---|---|---|
| **Authorization Code (with PKCE)** | SPAs and mobile apps | **Modern default** |
| **Authorization Code (legacy, no PKCE)** | Server-side web apps with a confidential client | Still used; PKCE recommended |
| **Client Credentials** | Service-to-service (no user) | Common for backend-to-backend |
| **Resource Owner Password Credentials** | Legacy — DON'T use for new apps | Deprecated |
| **Implicit** | Old SPA flow | Deprecated, replaced by Auth Code + PKCE |
| **Device Code** | TVs, CLI tools | Niche |

For your Evernorth React SPA, you used **Authorization Code with PKCE**. For service-to-service auth between microservices, you'd use **Client Credentials**.

---

## 3. Authorization Code with PKCE — Step by Step

PKCE (pronounced "pixie") = Proof Key for Code Exchange. Prevents code-interception attacks on public clients (SPAs, mobile apps).

```
User clicks "Login" in CSP Portal (React SPA)
   ↓
SPA generates a random code_verifier
SPA computes code_challenge = SHA256(code_verifier)
SPA redirects browser to Okta:
   /authorize?response_type=code&client_id=...&code_challenge=...&code_challenge_method=S256
   ↓
User authenticates with Okta (username/password, MFA, etc.)
   ↓
Okta redirects back to SPA with an authorization_code:
   https://csp.evernorth.com/callback?code=abc123
   ↓
SPA exchanges code + code_verifier for tokens:
   POST /token  { code: "abc123", code_verifier: "<original>" }
   ↓
Okta validates the verifier matches, issues:
   { access_token: "eyJ...", refresh_token: "eyJ...", id_token: "eyJ...", expires_in: 3600 }
   ↓
SPA stores tokens (httpOnly cookie or memory)
SPA calls API:
   GET /api/customers/42
   Authorization: Bearer eyJ...
   ↓
API validates JWT signature against Okta's JWKS endpoint
API responds with data
```

The PKCE step prevents an attacker who intercepts the authorization_code from exchanging it for tokens — they don't have the original `code_verifier`.

---

## 4. JWT — Anatomy

JWT (JSON Web Token) — three parts joined by dots:
```
eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJhbGljZUBldmVybm9ydGguY29tIiwiaWF0IjoxNzE0NTAwMDAwfQ.AbCdEf...
   header                        payload                                              signature
```

Each part is **Base64URL-encoded** (no padding, URL-safe).

### Header
```json
{
  "alg": "RS256",          // algorithm: RSA SHA-256
  "kid": "abc123-key-id",  // key ID — which signing key was used
  "typ": "JWT"
}
```

### Payload (claims)
```json
{
  "iss": "https://evernorth.okta.com",         // issuer
  "sub": "alice@evernorth.com",                 // subject (user ID)
  "aud": "csp-portal",                          // audience
  "exp": 1714503600,                            // expiration (Unix epoch seconds)
  "iat": 1714500000,                            // issued at
  "scope": "read:customers write:tickets",      // OAuth scopes
  "groups": ["csp-agents", "team-leads"]        // custom claims (e.g., Okta groups)
}
```

Standard claims: `iss`, `sub`, `aud`, `exp`, `iat`, `nbf` (not before), `jti` (JWT ID).

### Signature
HMAC or RSA signature over `base64url(header).base64url(payload)`. Server validates with the **public key** (RS256/ES256) or **shared secret** (HS256).

### What JWT is good at
- **Stateless**: server validates the token without DB lookup
- **Self-contained**: claims travel with the request
- **Decentralized**: any service with the public key can verify

### What JWT is NOT
- **Encrypted** (by default — JWS is signed, not encrypted; use JWE for encryption)
- **Revocable easily** (no "logout" — token is valid until `exp`; mitigations: short TTL + refresh tokens)
- **Suitable for sensitive data in claims** (anyone can decode)

---

## 5. ID Token vs Access Token vs Refresh Token

This is a common confusion point.

| Token | Purpose | Audience | Lifetime |
|---|---|---|---|
| **ID Token** | Proves USER IDENTITY (OpenID Connect) | The CLIENT app — to know who the user is | Short (minutes) |
| **Access Token** | Authorization to call APIs | The RESOURCE SERVER — bearer credential | Short (~1 hour) |
| **Refresh Token** | Get new access tokens without re-login | The AUTHORIZATION SERVER only | Long (days/weeks); rotate on each use |

**Critical**: an API should accept ONLY access tokens, NEVER ID tokens. ID tokens are for the client; access tokens are for the API.

Refresh tokens should be stored securely (httpOnly cookie on the SPA) and rotated on each use (refresh-token rotation).

---

## 6. Spring Security OAuth2 Resource Server

This is what you configure in your Spring Boot microservices to validate JWTs from Okta.

### Dependency
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

### Configuration
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://evernorth.okta.com/oauth2/default
          # Spring auto-fetches the JWKS endpoint from /.well-known/openid-configuration
```

### Security config class
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt
                .jwtAuthenticationConverter(customConverter())))
            .csrf(csrf -> csrf.disable())              // stateless API
            .sessionManagement(s -> s.sessionCreationPolicy(STATELESS));
        return http.build();
    }

    private Converter<Jwt, AbstractAuthenticationToken> customConverter() {
        // Map Okta groups → Spring Security authorities
        JwtAuthenticationConverter conv = new JwtAuthenticationConverter();
        conv.setJwtGrantedAuthoritiesConverter(jwt -> {
            Collection<String> groups = jwt.getClaimAsStringList("groups");
            return groups.stream()
                .map(g -> new SimpleGrantedAuthority("ROLE_" + g.toUpperCase()))
                .collect(Collectors.toList());
        });
        return conv;
    }
}
```

### Method-level security
```java
@PreAuthorize("hasRole('ADMIN')")
public void deleteUser(Long id) { ... }

@PreAuthorize("hasRole('AGENT') and #customerId == authentication.principal.subject")
public Customer getMyCustomer(Long customerId) { ... }
```

`@PreAuthorize` accepts SpEL — much more powerful than `@Secured`.

---

## 7. JWKS — Public Key Distribution

When Okta signs a JWT with its private key, your service validates with Okta's **public key** — published at:
```
https://evernorth.okta.com/oauth2/default/v1/keys
```

This is the **JWKS** (JSON Web Key Set) endpoint — returns:
```json
{
  "keys": [
    {
      "kty": "RSA",
      "kid": "abc123",
      "n": "...",   // RSA public modulus
      "e": "AQAB"
    },
    ...
  ]
}
```

Spring Security:
1. On startup, queries `/.well-known/openid-configuration` to discover the JWKS URL
2. Caches the public keys
3. On each request, looks up the JWT's `kid` (key ID) in the cache to validate signature
4. Periodically refreshes (key rotation handled automatically)

**Critical**: do NOT hard-code the public key in your config. Always use the JWKS endpoint. Okta rotates keys; hard-coded keys break.

---

## 8. Token Lifecycle in the Real World

```
   Time → → → → → → → → → → → → → → → → → → → → → → →

   00:00  Login. Okta issues access_token (60 min) + refresh_token (24 hours).
          SPA stores both. Calls /api/... with Bearer access_token.

   00:50  Access_token approaching expiry (10 min left).
          SPA proactively calls /token with grant_type=refresh_token + refresh_token.
          Okta issues new access_token + new refresh_token (rotation).
          Old refresh_token invalidated.

   01:00  Old access_token expired. New one in use; user never noticed.

   24:00  Refresh_token expires. SPA must redirect user to Okta for re-login.
```

### Best practices
- Short access_token TTL (15-60 min) — limits damage if leaked
- Refresh-token rotation — invalidate old refresh_token on each use
- Refresh tokens in **httpOnly secure cookies** — JS can't read them, mitigates XSS
- Access tokens in memory (or sessionStorage) — never in cookies (CSRF risk)

---

## 9. CSRF — Why It Matters Differently for JWT

**CSRF (Cross-Site Request Forgery)**: a malicious site triggers your browser to make a request to your real API, abusing the cookie that's automatically attached.

```
User logs into bank.com → browser stores session cookie
Same user visits attacker.com (without logging out)
attacker.com has hidden img: <img src="https://bank.com/transfer?to=attacker&amount=1000">
Browser auto-attaches the bank.com cookie → transfer happens
```

### CSRF protection patterns
- Anti-CSRF tokens in forms
- SameSite cookies (Lax / Strict)
- Custom request headers (browser blocks cross-origin requests with custom headers without CORS)

### Why stateless JWT auth doesn't need CSRF protection

Bearer tokens in the `Authorization` header are NOT auto-attached by the browser like cookies are. A malicious page can't make a request that automatically includes your token. So CSRF is moot for Bearer-token auth.

**Caveat**: if you store JWT in a cookie (some apps do), you ARE vulnerable to CSRF. Use Authorization header for SPAs.

---

## 10. CORS — Cross-Origin Resource Sharing

Browser security feature: by default, JavaScript can't make AJAX requests to a different origin (different scheme/host/port). The server has to explicitly allow it via response headers.

### How it works
1. Browser sends a **preflight** `OPTIONS` request to the API
2. API responds with `Access-Control-Allow-Origin`, `Access-Control-Allow-Methods`, `Access-Control-Allow-Headers`
3. If the response permits the actual request, the browser proceeds
4. Otherwise, the browser blocks the request

### Spring config
```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("https://csp.evernorth.com")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH")
            .allowedHeaders("Authorization", "Content-Type")
            .allowCredentials(true)
            .maxAge(3600);
    }
}
```

### Common gotchas
- `Access-Control-Allow-Origin: *` combined with `allowCredentials: true` is **invalid** — browsers reject it. Specify exact origins.
- CORS happens at the BROWSER level; backend-to-backend HTTP is unaffected.

---

## 11. Service-to-Service Auth (Client Credentials Flow)

When CSP service A calls CSP service B, there's no human user. Use **Client Credentials**:

```
Service A → Okta /token   { grant_type: "client_credentials", client_id: "service-a", client_secret: "..." }
   ↓
Okta returns: { access_token: "eyJ..." }   (no refresh_token; no user identity)
   ↓
Service A → Service B   Authorization: Bearer eyJ...
Service B validates JWT against Okta JWKS (same as user-flow tokens)
```

### When to use mTLS instead
For zero-trust mesh setups, mTLS (mutual TLS) authenticates services at the network layer. Service mesh (Istio, Linkerd) handles this transparently. Combine mTLS with JWT for two-factor service identity.

---

## 12. Tying Back to Your Real Evernorth Okta Migration

Your story (rehearse this):

> "We migrated 30+ Spring Boot microservices on the Customer Support Portal and Admin Portal from session-based auth to Okta SSO. The React SPA uses Authorization Code with PKCE — pretty secure for public clients. Each microservice runs Spring Security's OAuth2 Resource Server, validating JWTs against Okta's JWKS endpoint. We mapped Okta groups to Spring Security roles for `@PreAuthorize` checks. The hardest part was coordinating across onshore and offshore teams to validate the OAuth flow in every service across dev, SIT, UAT, and prod environments before the production rollout. Zero auth-related incidents during cutover."

If they probe deeper:
- "Why JWT and not session?" → stateless, scales horizontally, no shared session store needed
- "How do you revoke a token?" → can't directly; use short TTL + refresh-token rotation; for force-logout use a token revocation list (rare)
- "How do you propagate user identity downstream?" → forward the JWT in the Authorization header
- "What if Okta is down?" → JWKS is cached; tokens validate locally. Login is impacted, but existing tokens keep working until expiry.

---

## 13. Test Your Understanding

1. The four OAuth roles?
2. Why use PKCE on a SPA?
3. JWT three parts? Standard claims?
4. ID Token vs Access Token vs Refresh Token — purpose of each?
5. What's JWKS? Why not hard-code the public key?
6. Why doesn't Bearer-token auth need CSRF protection?
7. Authorization Code flow — describe the steps.
8. Spring Security: what does `@EnableWebSecurity` give you, and how do you wire JWT validation?

---

## Next

Drill `02-qa.md`. That completes Tier 1 (topics 1-8). Move to Tier 2 (topic 9 onward).
