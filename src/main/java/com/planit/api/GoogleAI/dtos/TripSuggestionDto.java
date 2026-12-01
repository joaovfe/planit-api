package com.planit.api.GoogleAI.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Sugestão de destino; no JSON, o texto sai em {@code message}. */
public class TripSuggestionDto extends AiTextResponse {

    public TripSuggestionDto(String message) {
        super(message);
    }

    @JsonProperty("message")
    public String getMessage() {
        return getText();
    }
}
