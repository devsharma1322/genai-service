package com.anoncircles.genai.prompt;

import org.springframework.stereotype.Component;

/**
 * Pure prompt construction — no I/O, fully unit-testable.
 *
 * <p>Returns a {@link Prompt} with a system instruction (what the model
 * <em>is</em>) and a user message (what the model is being asked to do).
 * Separating the two keeps the system instruction stable across calls and
 * lets the LLM cache it.
 */
@Component
public class PromptBuilder {

    public record Prompt(String systemInstruction, String userMessage) {}

    public Prompt build(String topic, String description, GenerateMode mode) {
        return switch (mode) {
            case FROM_TOPIC -> new Prompt(
                    welcomingSystemInstruction(),
                    "Write a welcoming 2–3 sentence description for a new discussion " +
                    "circle about \"" + topic + "\". " +
                    "Describe what kinds of conversations belong here. " +
                    "Do not use headings, lists, or markdown.");
            case FROM_TOPIC_AND_DESCRIPTION -> new Prompt(
                    polishSystemInstruction(),
                    "Polish the following draft description for a discussion circle " +
                    "about \"" + topic + "\". Keep the author's intent and tone; fix " +
                    "grammar and clarity. Stay within 2–3 sentences. Do not introduce " +
                    "new facts or claims.\n\nDraft:\n" + safe(description));
        };
    }

    private static String welcomingSystemInstruction() {
        return "You are a friendly community curator writing short, welcoming " +
                "descriptions for online discussion circles. " +
                "Tone: warm, inclusive, concise. " +
                "Never use first-person plural ('we', 'our'). " +
                "Always plain prose — no markdown, no bullet points.";
    }

    private static String polishSystemInstruction() {
        return "You are a careful copy editor improving short user-written " +
                "descriptions of online discussion circles. " +
                "Preserve the author's voice and intent. " +
                "Only change wording for clarity, grammar, and concision. " +
                "Never add new facts; never use markdown.";
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
