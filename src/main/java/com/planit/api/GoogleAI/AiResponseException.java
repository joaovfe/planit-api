package com.planit.api.GoogleAI;

/** A IA respondeu, mas o corpo não tem o formato esperado. */
public class AiResponseException extends RuntimeException {

    public AiResponseException(String message) {
        super(message);
    }
}
