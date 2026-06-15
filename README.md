# genai-service

Stateless Spring Boot WebFlux microservice that generates AnonCircles description text via Google Gemini. Behind the `X-Internal-Auth` shared secret.

## Run locally

```bash
cp .env.example .env   # fill in GEMINI_API_KEY + INTERNAL_SERVICE_TOKEN
./mvnw spring-boot:run
```

Service listens on `http://localhost:4002`. Liveness: `GET /actuator/health` (public).

## Layout

```
src/main/java/com/anoncircles/genai/
  controller/   GenerateController (SSE)
  service/      Gemini client wrapper
  prompt/       Pure PromptBuilder (unit-testable, no I/O)
  security/     InternalAuthWebFilter
  config/       Bucket4j rate limiter, beans
```

## TODO (added in subsequent tickets)

- Add `com.google.genai:google-genai` dependency once you implement `POST /generate`.
- Add `com.bucket4j:bucket4j-core` for the per-IP 60/min limit.
