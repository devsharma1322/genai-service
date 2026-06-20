package com.anoncircles.genai.unit;

import com.anoncircles.genai.service.GeminiGenaiProvider;
import com.anoncircles.genai.service.GenaiProvider;
import com.anoncircles.genai.service.MockGenaiProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Inverse of {@code MockActiveWhenKeyBlankTest}: with a non-empty
 * {@code genai.gemini.api-key} the real {@link GeminiGenaiProvider} is wired
 * and {@link MockGenaiProvider} is excluded from the context entirely.
 *
 * <p>The "key" used here is a fake placeholder string — the Gemini SDK builds
 * the {@code Client} lazily, so no network call is made at context startup.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "genai.gemini.api-key=test-fake-gemini-key-NOT-real",
        "genai.internal-auth.token=test-internal-token",
})
class GeminiActiveWhenKeySetTest {

    @org.springframework.beans.factory.annotation.Autowired
    ApplicationContext ctx;

    @Test
    void geminiProvider_isWired_mockProvider_isAbsent() {
        GenaiProvider provider = ctx.getBean(GenaiProvider.class);
        assertThat(provider).isInstanceOf(GeminiGenaiProvider.class);
        assertThat(ctx.getBeansOfType(MockGenaiProvider.class)).isEmpty();
    }
}
