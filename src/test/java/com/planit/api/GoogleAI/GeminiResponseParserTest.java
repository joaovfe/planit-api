package com.planit.api.GoogleAI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GeminiResponseParserTest {

    private final GeminiResponseParser parser = new GeminiResponseParser();

    private static Map<String, Object> body(Object part) {
        return Map.of("candidates", List.of(Map.of("content", Map.of("parts", List.of(part)))));
    }

    @Test
    void extractsTheTextOfTheFirstPartOfTheFirstCandidate() {
        assertThat(parser.extractText(body(Map.of("text", "Viaje!")))).isEqualTo("Viaje!");
    }

    @Test
    void rejectsANullBodyAsEmpty() {
        assertThatThrownBy(() -> parser.extractText(null))
                .isInstanceOf(EmptyAiResponseException.class);
    }

    @Test
    void rejectsABodyWithoutCandidatesAsEmpty() {
        assertThatThrownBy(() -> parser.extractText(Map.of("outro", 1)))
                .isInstanceOf(EmptyAiResponseException.class);
    }

    @Test
    void rejectsAnEmptyCandidateList() {
        assertThatThrownBy(() -> parser.extractText(Map.of("candidates", List.of())))
                .isExactlyInstanceOf(AiResponseException.class);
    }

    @Test
    void rejectsACandidateWithoutContent() {
        assertThatThrownBy(() -> parser.extractText(Map.of("candidates", List.of(Map.of()))))
                .isExactlyInstanceOf(AiResponseException.class);
    }

    @Test
    void rejectsAPartWithoutText() {
        assertThatThrownBy(() -> parser.extractText(body(Map.of())))
                .isExactlyInstanceOf(AiResponseException.class);
    }
}
