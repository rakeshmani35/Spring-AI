# Spring-Authorization-Server — Phase 5.1

Standalone authorization server for the existing Spring-AI-MCP-Server-Database project. No Spring AI, database, Docker, API gateway, or LLM API key is required. This phase issues OAuth 2.0 JWT access tokens; Phase 5.2 will make the existing MCP server validate them.

## Stack
Java 17, Spring Boot 3.5.15, Maven, Spring Security, Spring Authorization Server (version managed by Boot).

## 1. Start in IntelliJ on Windows 11
1. Extract this ZIP and open the directory containing pom.xml as a Maven project.
2. Select JDK 17 (21 also works with Java 17 compilation target), reload Maven.
3. Check that port 9000 is free: `netstat -ano | findstr :9000`.
4. Set environment variables in Run > Edit Configurations if you want non-default local credentials:
   - MCP_TEST_CLIENT_SECRET
   - MCP_DEMO_USER_PASSWORD
5. Run AuthorizationServerApplication, or use the project PowerShell terminal:
   ```powershell
   mvn clean test
   mvn spring-boot:run
   ```
   The server listens only on IPv4 loopback, 127.0.0.1:9000. The configured issuer string is http://localhost:9000. Use this issuer consistently when configuring the MCP server.

## 2. Verify OAuth endpoints
Open these URLs in your browser (the application is not a REST business service):

- http://localhost:9000/.well-known/oauth-authorization-server — discovery metadata including token and authorization endpoints.
- http://localhost:9000/oauth2/jwks — public RSA keys, not private keys.

If localhost resolves to IPv6 and you get a connection error on Windows, use 127.0.0.1 for the HTTP request or correct your localhost mapping; retain the configured issuer string unless modifying it consistently on both servers.

OpenID Connect is not enabled here: use OAuth metadata, not /.well-known/openid-configuration.

## 3. Client Credentials flow with Postman (do this first)
Import `postman/Phase-5.1.postman_collection.json` into Postman for ready-made positive and negative requests, or configure manually below. Update the collection variable clientSecret if overridden; use only demo credentials in a shared collection.
This flow authenticates the application, not a human user.

| Setting | Value |
|---|---|
| Method | POST |
| URL | http://localhost:9000/oauth2/token |
| Authorization | Basic Auth |
| Username | mcp-test-client |
| Password | local-demo-client-secret (or your environment override) |
| Body | x-www-form-urlencoded |
| grant_type | client_credentials |
| scope | mcp.read transaction.read |

Expected HTTP 200 and fields access_token, token_type Bearer, expires_in (approximately 600), scope. Access tokens expire after 10 minutes. There is no refresh token in this flow.

Alternative Windows PowerShell command:
```powershell
curl.exe -u "mcp-test-client:local-demo-client-secret" -X POST "http://localhost:9000/oauth2/token" -H "Content-Type: application/x-www-form-urlencoded" --data-urlencode "grant_type=client_credentials" --data-urlencode "scope=mcp.read transaction.read"
```
Use only demo values at the command line; do not place real secrets in terminal history.

JWT claims to check:
- iss: http://localhost:9000
- sub: mcp-test-client
- aud: ["http://127.0.0.1:9292/mcp"]
- scope: mcp.read and transaction.read
- iat: issuance timestamp, exp: expiration timestamp (10 minutes later).
- header alg: RS256, kid: current key ID.
The token is signed, not encrypted. Never paste real access tokens into online JWT decoders, shared chat, or logs.

Optional local decoding in PowerShell (note this is inspection only, not signature verification):
```powershell
$token = Read-Host "Paste local demo access token"
$payload = $token.Split('.')[1].Replace('-', '+').Replace('_', '/')
$payload = $payload.PadRight($payload.Length + ((4 - $payload.Length % 4) % 4), '=')
[Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($payload)) |
    ConvertFrom-Json | ConvertTo-Json
```

## 4. Negative tests
- Wrong Basic password: HTTP 401 invalid_client.
- scope=transaction.write: HTTP 400 invalid_scope.
- Missing client credentials: authentication error.
- After retrieving a token, confirm that its aud matches the MCP endpoint exactly.

## 5. Authorization Code + PKCE with Postman (optional second flow)
This flow authenticates an actual user, not just the client.
A separate public client uses no client secret and requires PKCE. Only demo data should be used with Postman's hosted callbacks.

In the Postman desktop app Authorization tab choose OAuth 2.0, Configure New Token:
- Grant Type: Authorization Code (With PKCE)
- Callback URL: https://oauth.pstmn.io/v1/callback (if Postman selects the browser callback https://oauth.pstmn.io/v1/browser-callback, that exact URI is registered too)
- Auth URL: http://localhost:9000/oauth2/authorize
- Access Token URL: http://localhost:9000/oauth2/token
- Client ID: mcp-postman-pkce
- Client Secret: blank
- Code Challenge Method: SHA-256 (S256)
- Scope: mcp.read transaction.read
- Client Authentication: Send client credentials in body (public client ID only; no Basic header/secret)
- State: use Postman's secure generated state or randomly generate a fresh unpredictable value for the flow.

Click Get New Access Token. Sign in with analyst / local-demo-user-password (or your environment override), review and approve requested scopes. Postman exchanges the authorization code and verifier for the JWT. Expected sub: analyst. If a different callback is displayed by your version, register that exact verified redirect URI in OAuthClientConfig and restart. Do not disable PKCE.

No refresh tokens are configured in this lab. Use a new authorization flow when the token expires.

## 6. Code walkthrough
- SecurityConfig: first filter chain handles OAuth protocol endpoints; second handles browser login, with form CSRF protection. OAuth protocol-specific handling is supplied by Spring Authorization Server.
- OAuthClientConfig: BCrypt encodes credentials; defines one confidential and one public client; both are dedicated to the MCP audience.
- JwtConfig: RSA key pair, public JWKS, JWT decoder, and access-token audience claim customizer.
- application.yml: port, issuer, audience, environment overrides.

## 7. Test / validation
Run `mvn clean test` to run the four integration tests covering token signature decoding, claims, secret rejection, invalid scope, metadata and public JWKS. Run `mvn spring-boot:run` after successful tests.
These tests exercise the client credentials flow. Interactive PKCE is a manual Postman test in this phase.

## 8. Boundaries and next phase
This is a local learning lab with deliberately simple local-only example credentials and in-memory registrations, users, authorizations and consent. RSA keys are regenerated on each startup, so old tokens will no longer verify against the new key. For enterprise use: TLS, durable/rotatable signing keys, persistent authorization and client records, real identity management, access policy, secret management, and audit controls.

The scope claims are just permissions asserted by the authorization server; the MCP resource server must enforce them. This phase does NOT secure /mcp yet. It uses a fixed resource audience for the two dedicated clients, not full RFC 8707 resource negotiation, protected-resource metadata, or dynamic client registration. Those MCP-specific interoperability decisions belong to later phases; do not assume Copilot can log in automatically yet. GitHub authentication is independent of this authorization server.

Phase 5.2: add OAuth 2 Resource Server to Spring-AI-MCP-Server-Database, validate issuer/audience/signature/expiration, and enforce mcp.read on /mcp and transaction.read on debug endpoints. Do not change or remove the existing database read-only safeguards.

## Official references
- https://docs.spring.io/spring-authorization-server/reference/getting-started.html
- https://docs.spring.io/spring-authorization-server/reference/configuration-model.html
- https://docs.spring.io/spring-authorization-server/reference/guides/how-to-pkce.html
