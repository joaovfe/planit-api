package com.planit.api.GoogleAI;

import static org.assertj.core.api.Assertions.assertThat;

import com.planit.api.models.DestinationModel;
import com.planit.api.models.DestinationTypeModel;
import java.util.List;
import org.junit.jupiter.api.Test;

class TravelPromptFactoryTest {

    private final TravelPromptFactory factory = new TravelPromptFactory();

    @Test
    void destinationSuggestionListsEveryDestinationAndTheUserPreferences() {
        List<DestinationModel> destinations =
                List.of(
                        DestinationModel.builder().name("Paris").country("França").build(),
                        DestinationModel.builder().name("Roma").country("Itália").build());

        String prompt = factory.destinationSuggestion("Itália", "quente", "verão", destinations);

        assertThat(prompt)
                .isEqualTo(
                        "Você é um assistente especializado em viagens. O usuário tem interesse"
                                + " em visitar Itália, prefere viajar em climas quente e gosta da"
                                + " estação verão. Com base nessas preferências, aqui estão algumas"
                                + " opções de destinos que ele poderia explorar: Aqui estão algumas"
                                + " opções de destinos:\n"
                                + "- Paris (França)\n"
                                + "- Roma (Itália)\n"
                                + "Por favor, recomende um desses destinos de forma atrativa e"
                                + " envolvente, em até 3 parágrafos curtos.");
    }

    @Test
    void destinationSuggestionWithoutDestinationsKeepsOnlyTheHeader() {
        String prompt = factory.destinationSuggestion("Itália", "quente", "verão", List.of());

        assertThat(prompt)
                .contains("explorar: Aqui estão algumas opções de destinos:\nPor favor, recomende");
    }

    @Test
    void baggageListNamesTheDestinationAndItsType() {
        DestinationTypeModel type = DestinationTypeModel.builder().id(1).name("Praia").build();
        DestinationModel destination =
                DestinationModel.builder().name("Fortaleza").type(type).build();

        String prompt = factory.baggageList(destination);

        assertThat(prompt)
                .startsWith(
                        "Você é um assistente de viagens. Um usuário está se preparando para uma"
                                + " viagem para Fortaleza, do tipo "
                                + type
                                + ".\n")
                .endsWith("- Garrafa de água reutilizável\n- Jaqueta impermeável");
    }
}
