package com.planit.api.GoogleAI;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.planit.api.GoogleAI.dtos.TripSuggestionDto;
import com.planit.api.baggage.dtos.BaggageItemDto;
import org.junit.jupiter.api.Test;

/** Garante que unificar as duas respostas da IA não muda o contrato JSON da API. */
class AiTextResponseJsonTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void tripSuggestionIsSerializedWithTheMessageField() throws Exception {
        assertThat(mapper.writeValueAsString(new TripSuggestionDto("Vá a Roma")))
                .isEqualTo("{\"message\":\"Vá a Roma\"}");
    }

    @Test
    void baggageSuggestionIsSerializedWithTheDescriptionField() throws Exception {
        assertThat(mapper.writeValueAsString(new BaggageItemDto("- Mochila")))
                .isEqualTo("{\"description\":\"- Mochila\"}");
    }
}
