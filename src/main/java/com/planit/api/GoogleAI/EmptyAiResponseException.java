package com.planit.api.GoogleAI;

/** A IA respondeu sem nenhum candidato de resposta. */
public class EmptyAiResponseException extends AiResponseException {

    public EmptyAiResponseException() {
        super("A IA não devolveu nenhum candidato de resposta");
    }
}
