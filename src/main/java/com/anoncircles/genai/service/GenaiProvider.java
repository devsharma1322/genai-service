package com.anoncircles.genai.service;

import com.anoncircles.genai.prompt.PromptBuilder;
import reactor.core.publisher.Flux;

/**
 * Streams a description back token-by-token.
 *
 * <p>Two implementations:
 * <ul>
 *   <li>{@code MockGenaiProvider} (default) — returns a templated description
 *       in small chunks, so the SSE + UI streaming path can be demoed without
 *       a paid Gemini key.</li>
 *   <li>{@code GeminiGenaiProvider} (planned, profile-gated) — calls Google
 *       Gen AI Java SDK on {@code gemini-2.5-flash}. Added in a follow-up
 *       ticket. The contract stays the same so the controller doesn't change.</li>
 * </ul>
 *
 * <p>Implementations <strong>must not</strong> surface upstream failures — wrap
 * them as {@link reactor.core.publisher.Flux#error(Throwable)} so the
 * controller's {@code onErrorResume} can emit a single
 * {@code {"status":"UNAVAILABLE"}} SSE event and complete cleanly.
 */
public interface GenaiProvider {
    Flux<String> stream(PromptBuilder.Prompt prompt);
}
