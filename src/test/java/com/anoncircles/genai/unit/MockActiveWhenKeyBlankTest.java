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
 * Verifies provider wiring is correctly profile-gated:
 *
 * <ul>
 *   <li>With {@code genai.gemini.api-key} blank (default), the mock provider
 *       wins and the real Gemini provider is never instantiated.</li>
 *   <li>With the property set to a non-empty value, the real Gemini provider
 *       is selected and the mock is excluded — see
 *       {@code GeminiActiveWhenKeySetTest} for the inverse direction.</li>
 * </ul>
 */
@SpringBootTest
@TestPropertySource(properties = {
        "genai.gemini.api-key=",
        "genai.internal-auth.token=test-internal-token",
})
class MockActiveWhenKeyBlankTest {

    @org.springframework.beans.factory.annotation.Autowired
    ApplicationContext ctx;

    @Test
    void mockProvider_isWired_geminiProvider_isAbsent() {
        GenaiProvider provider = ctx.getBean(GenaiProvider.class);
        assertThat(provider).isInstanceOf(MockGenaiProvider.class);
        assertThat(ctx.getBeansOfType(GeminiGenaiProvider.class)).isEmpty();
    }
}
