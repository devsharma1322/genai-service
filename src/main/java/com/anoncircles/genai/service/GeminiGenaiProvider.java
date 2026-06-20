package com.anoncircles.genai.service;

import com.anoncircles.genai.prompt.PromptBuilder;
import com.google.genai.Client;
import com.google.genai.ResponseStream;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.List;

/**
 * Real Gemini-backed {@link GenaiProvider}. Activates only when
 * {@code genai.gemini.api-key} is non-empty (i.e. {@code GEMINI_API_KEY} env
 * var was supplied); otherwise {@link MockGenaiProvider} takes over and the
 * Gemini SDK is never instantiated.
 *
 * <p>Streams tokens from {@code gemini-2.5-flash} via the official
 * {@code com.google.genai} SDK. The SDK exposes a blocking
 * {@link ResponseStream} iterator, so calls run on
 * {@link Schedulers#boundedElastic()} and emit each chunk through a Flux —
 * preserving the controller's SSE streaming semantics with no buffering.
 *
 * <p>Upstream failures (network, quota, auth) propagate as {@code Flux.error}
 * so the controller's {@code onErrorResume} branch can emit a single
 * {@code {"status":"UNAVAILABLE"}} event and complete cleanly. The exception
 * message is intentionally generic (not the raw upstream error) to avoid
 * leaking API details to downstream callers.
 */
@Slf4j
@Component
@ConditionalOnExpression("'${genai.gemini.api-key:}'.length() > 0")
public class GeminiGenaiProvider implements GenaiProvider {

    private final Client client;
    private final String model;

    public GeminiGenaiProvider(
            @Value("${genai.gemini.api-key}") String apiKey,
            @Value("${genai.gemini.model:gemini-2.5-flash}") String model) {
        this.client = Client.builder().apiKey(apiKey).build();
        this.model = model;
        log.info("GeminiGenaiProvider active — model={}", model);
    }

    @Override
    public Flux<String> stream(PromptBuilder.Prompt prompt) {
        Content userContent = Content.builder()
                .role("user")
                .parts(List.of(Part.fromText(prompt.userMessage())))
                .build();

        GenerateContentConfig config = GenerateContentConfig.builder()
                .systemInstruction(Content.fromParts(Part.fromText(prompt.systemInstruction())))
                .build();

        return Flux.<String>create(sink -> {
            try (ResponseStream<GenerateContentResponse> stream =
                         client.models.generateContentStream(model, List.of(userContent), config)) {
                for (GenerateContentResponse response : stream) {
                    if (sink.isCancelled()) return;
                    String text = response.text();
                    if (text != null && !text.isEmpty()) {
                        sink.next(text);
                    }
                }
                sink.complete();
            } catch (Exception ex) {
                log.warn("Gemini streaming failed: {}", ex.getMessage());
                sink.error(new GenaiUpstreamException("Gemini upstream failed", ex));
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @PreDestroy
    void shutdown() {
        try {
            client.close();
        } catch (Exception ignored) {
            // best-effort close
        }
    }
}
