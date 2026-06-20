package com.anoncircles.genai.unit;

import com.anoncircles.genai.prompt.GenerateMode;
import com.anoncircles.genai.prompt.PromptBuilder;
import com.anoncircles.genai.prompt.PromptBuilder.Prompt;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PromptBuilderTest {

    private final PromptBuilder builder = new PromptBuilder();

    @Test
    void fromTopic_buildsWelcomingPrompt() {
        Prompt p = builder.build("rust", null, GenerateMode.FROM_TOPIC);
        assertThat(p.systemInstruction())
                .contains("community curator")
                .contains("no markdown");
        assertThat(p.userMessage())
                .contains("\"rust\"")
                .contains("welcoming")
                .contains("2–3 sentence");
    }

    @Test
    void fromTopicAndDescription_buildsPolishPrompt() {
        Prompt p = builder.build("haskell", "lambda land", GenerateMode.FROM_TOPIC_AND_DESCRIPTION);
        assertThat(p.systemInstruction())
                .contains("copy editor")
                .contains("Preserve the author's voice");
        assertThat(p.userMessage())
                .contains("Polish")
                .contains("\"haskell\"")
                .contains("lambda land");
    }

    @Test
    void polish_handlesNullDescriptionWithoutNullInOutput() {
        Prompt p = builder.build("topic", null, GenerateMode.FROM_TOPIC_AND_DESCRIPTION);
        assertThat(p.userMessage()).doesNotContain("null");
    }

    @Test
    void shortTopicStillProducesValidPrompt() {
        Prompt p = builder.build("k8s", null, GenerateMode.FROM_TOPIC);
        assertThat(p.userMessage()).contains("\"k8s\"");
    }

    @Test
    void longDraftAtBoundaryDoesNotTruncate() {
        String draft = "x".repeat(500);
        Prompt p = builder.build("topic", draft, GenerateMode.FROM_TOPIC_AND_DESCRIPTION);
        assertThat(p.userMessage()).contains(draft);
    }
}
