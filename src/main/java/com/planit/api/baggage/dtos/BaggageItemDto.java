package com.planit.api.baggage.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.planit.api.GoogleAI.dtos.AiTextResponse;

/** Sugestão de itens de bagagem; no JSON, o texto sai em {@code description}. */
public class BaggageItemDto extends AiTextResponse {

    public BaggageItemDto(String description) {
        super(description);
    }

    @JsonProperty("description")
    public String getDescription() {
        return getText();
    }
}
