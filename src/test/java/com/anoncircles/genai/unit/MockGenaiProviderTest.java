package com.anoncircles.genai.unit;

import com.anoncircles.genai.prompt.GenerateMode;
import com.anoncircles.genai.prompt.PromptBuilder;
import com.anoncircles.genai.service.MockGenaiProvider;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class MockGenaiProviderTest {

    private final PromptBuilder builder = new PromptBuilder();
    private final MockGenaiProvider provider = new MockGenaiProvider();

    @Test
    void fromTopic_emitsAtLeastOneChunk_thatMentionsTheTopic() {
        PromptBuilder.Prompt prompt = builder.build("rust", null, GenerateMode.FROM_TOPIC);

        String joined = String.join("",
                provider.stream(prompt).collectList().block(Duration.ofSeconds(10)));

        assertThat(joined).contains("rust");
        assertThat(joined).isNotBlank();
    }

    @Test
    void polishMode_emitsResponseThatMentionsTheTopic() {
        PromptBuilder.Prompt prompt = builder.build("haskell", "lambda land",
                GenerateMode.FROM_TOPIC_AND_DESCRIPTION);
        String joined = String.join("",
                provider.stream(prompt).collectList().block(Duration.ofSeconds(10)));
        assertThat(joined).contains("haskell");
    }

    @Test
    void streamProducesMultipleChunks() {
        PromptBuilder.Prompt prompt = builder.build("scala", null, GenerateMode.FROM_TOPIC);
        StepVerifier.create(provider.stream(prompt))
                .recordWith(java.util.ArrayList::new)
                .thenConsumeWhile(s -> true)
                .consumeRecordedWith(list -> assertThat(list.size()).isGreaterThan(3))
                .verifyComplete();
    }
}
