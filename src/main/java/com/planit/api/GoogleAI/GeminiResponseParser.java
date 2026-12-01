package com.planit.api.GoogleAI;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Extrai o texto de {@code candidates[0].content.parts[0].text} da resposta do Gemini. */
@Component
public class GeminiResponseParser {

    /**
     * Devolve o texto da primeira resposta.
     *
     * @throws EmptyAiResponseException se o corpo for nulo ou não tiver {@code candidates}
     * @throws AiResponseException se o corpo tiver outro formato que não o esperado
     */
    public String extractText(Map<?, ?> body) {
        if (body == null || !body.containsKey("candidates")) {
            throw new EmptyAiResponseException();
        }
        Map<?, ?> candidate = asMap(firstOf(body.get("candidates")));
        Map<?, ?> content = asMap(candidate.get("content"));
        Map<?, ?> part = asMap(firstOf(content.get("parts")));
        Object text = part.get("text");
        if (text == null) {
            throw new AiResponseException("A resposta da IA não tem o campo text");
        }
        return text.toString();
    }

    private static Object firstOf(Object value) {
        if (value instanceof List<?> list && !list.isEmpty()) {
            return list.get(0);
        }
        throw new AiResponseException("A resposta da IA tem uma lista vazia ou ausente");
    }

    private static Map<?, ?> asMap(Object value) {
        if (value instanceof Map<?, ?> map) {
            return map;
        }
        throw new AiResponseException("A resposta da IA tem um objeto ausente ou inválido");
    }
}
