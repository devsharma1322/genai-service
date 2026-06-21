package com.anoncircles.genai.service;

import com.anoncircles.genai.prompt.PromptBuilder;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

/**
 * Templated, no-network description generator.
 *
 * <p><strong>Temporarily disabled</strong> — the {@code @Component} annotation
 * is commented out so Spring never picks this up. {@link GeminiGenaiProvider}
 * is now the only candidate bean for {@link GenaiProvider}, which forces any
 * wiring problem (missing API key, SDK init failure, etc.) to surface as a
 * loud startup error instead of silently falling back to mock output.
 *
 * <p>The class is kept compiled so the conditional-wiring tests still type-check;
 * re-enable by uncommenting the annotations to restore the dual-provider setup.
 */
@Slf4j
// @org.springframework.stereotype.Component
// @org.springframework.boot.autoconfigure.condition.ConditionalOnExpression("'${genai.gemini.api-key:}'.length() == 0")
public class MockGenaiProvider implements GenaiProvider {

    private static final Duration TOKEN_DELAY = Duration.ofMillis(80);

    @Override
    public Flux<String> stream(PromptBuilder.Prompt prompt) {
        log.info("MockGenaiProvider streaming for prompt: '{}'",
                truncate(prompt.userMessage(), 80));
        String text = mockResponseFor(prompt.userMessage());
        List<String> tokens = chunkify(text);
        return Flux.fromIterable(tokens)
                .delayElements(TOKEN_DELAY);
    }

    /** Very loose templating — picks one of two canned answers based on mode hints. */
    private static String mockResponseFor(String userMessage) {
        String topic = extractTopic(userMessage);
        if (userMessage.startsWith("Polish")) {
            return "A welcoming space for thoughtful conversation about " + topic +
                    ". Members swap perspectives, share favourite resources, and unpack " +
                    "the tricky parts together. Beginners and old hands equally welcome.";
        }
        return "Curious about " + topic + "? This circle is for sharing experiences, " +
                "trading questions, and learning together. Drop in with a hot take, an " +
                "honest beginner question, or a deep-dive — all are welcome.";
    }

    /** Splits on whitespace + punctuation, then re-attaches spaces. */
    private static List<String> chunkify(String text) {
        String[] words = text.split("(?<=\\s)");
        return Arrays.asList(words);
    }

    /** Pulls the topic out of the user message — bounded between quotes. */
    private static String extractTopic(String userMessage) {
        int start = userMessage.indexOf('"');
        int end = userMessage.indexOf('"', start + 1);
        if (start < 0 || end < 0) return "this topic";
        return userMessage.substring(start + 1, end);
    }

    private static String truncate(String s, int max) {
        return s == null ? "" : (s.length() <= max ? s : s.substring(0, max) + "…");
    }
}
