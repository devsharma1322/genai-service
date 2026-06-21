package com.anoncircles.genai.integration;

import com.anoncircles.genai.security.InternalAuthWebFilter;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * End-to-end tests for {@code POST /generate}.
 *
 * <p><strong>Currently disabled</strong> — these tests previously depended on
 * {@code MockGenaiProvider} being wired with a blank {@code GEMINI_API_KEY}.
 * The Mock is now disabled (see {@code GeminiGenaiProvider} Javadoc), so any
 * test that hits {@code /generate} would attempt a real network call to
 * Gemini. Re-enable when Mock is restored, or rewrite to inject a Mockito
 * mock for {@code GenaiProvider}.
 */
@Disabled("Mock provider disabled — see GeminiGenaiProvider Javadoc")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class GenerateIntegrationTest {

    @Autowired WebTestClient webTestClient;

    private static final String VALID_TOKEN = "test-internal-token";

    @Test
    void postWithoutAuthHeader_isRejectedAs401() {
        webTestClient.post().uri("/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body("rust", null, "FROM_TOPIC"))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void postWithWrongAuthHeader_isRejectedAs401() {
        webTestClient.post().uri("/generate")
                .header(InternalAuthWebFilter.HEADER, "wrong-token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body("rust", null, "FROM_TOPIC"))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void postFromTopic_streamsEventsBack() {
        String response = webTestClient.post().uri("/generate")
                .header(InternalAuthWebFilter.HEADER, VALID_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body("rust", null, "FROM_TOPIC"))
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .returnResult(String.class)
                .getResponseBody()
                .collectList()
                .block()
                .stream()
                .reduce("", (a, b) -> a + b);

        // SSE body contains the topic somewhere in the mock-generated description.
        org.assertj.core.api.Assertions.assertThat(response).contains("rust");
    }

    @Test
    void polishMode_requiresDescription_otherwise400() {
        webTestClient.post().uri("/generate")
                .header(InternalAuthWebFilter.HEADER, VALID_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body("rust", null, "FROM_TOPIC_AND_DESCRIPTION"))
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void polishMode_withDescription_returnsOk() {
        webTestClient.post().uri("/generate")
                .header(InternalAuthWebFilter.HEADER, VALID_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body("rust", "low-level systems thing", "FROM_TOPIC_AND_DESCRIPTION"))
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void invalidTopic_returns400() {
        webTestClient.post().uri("/generate")
                .header(InternalAuthWebFilter.HEADER, VALID_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body("ab", null, "FROM_TOPIC"))   // too short (min 3)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void healthIsPublic() {
        webTestClient.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    private static java.util.Map<String, Object> body(String topic, String description, String mode) {
        java.util.Map<String, Object> b = new java.util.HashMap<>();
        b.put("topic", topic);
        if (description != null) b.put("description", description);
        b.put("mode", mode);
        return b;
    }
}
