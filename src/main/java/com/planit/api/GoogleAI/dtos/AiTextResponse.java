package com.planit.api.GoogleAI.dtos;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Texto devolvido pela IA. As respostas da API expõem esse texto com nomes de campo diferentes
 * ({@code message} e {@code description}); cada subclasse mantém o seu nome para não mudar o JSON.
 */
public abstract class AiTextResponse {

    private final String text;

    protected AiTextResponse(String text) {
        this.text = text;
    }

    @JsonIgnore
    public String getText() {
        return text;
    }
}
