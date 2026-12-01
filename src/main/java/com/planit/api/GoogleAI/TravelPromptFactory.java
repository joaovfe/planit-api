package com.planit.api.GoogleAI;

import com.planit.api.models.DestinationModel;
import java.util.List;
import org.springframework.stereotype.Component;

/** Monta os prompts de viagem enviados à IA. É o único lugar onde o texto dos prompts muda. */
@Component
public class TravelPromptFactory {

    /** Prompt que pede uma recomendação entre os destinos cadastrados. */
    public String destinationSuggestion(
            String country, String climate, String season, List<DestinationModel> destinations) {
        StringBuilder destinationsText =
                new StringBuilder("Aqui estão algumas opções de destinos:\n");
        for (DestinationModel destination : destinations) {
            destinationsText.append(
                    String.format("- %s (%s)\n", destination.getName(), destination.getCountry()));
        }

        return String.format(
                "Você é um assistente especializado em viagens. O usuário tem interesse em"
                        + " visitar %s, prefere viajar em climas %s e gosta da estação %s. "
                        + "Com base nessas preferências, aqui estão algumas opções de"
                        + " destinos que ele poderia explorar: %s"
                        + "Por favor, recomende um desses destinos de forma atrativa e"
                        + " envolvente, em até 3 parágrafos curtos.",
                country, climate, season, destinationsText);
    }

    /** Prompt que pede a lista de itens essenciais de bagagem para um destino. */
    public String baggageList(DestinationModel destination) {
        return String.format(
                "Você é um assistente de viagens. Um usuário está se preparando para uma"
                        + " viagem para %s, do tipo %s.\n"
                        + "Com base nisso, gere uma lista de até 7 itens essenciais que ele"
                        + " deve levar na bagagem. "
                        + "Seja objetivo e direto. Retorne apenas a lista, sem"
                        + " explicações.\n\n"
                        + "Exemplo de formato:\n"
                        + "- Mochila leve\n"
                        + "- Garrafa de água reutilizável\n"
                        + "- Jaqueta impermeável",
                destination.getName(), destination.getType());
    }
}
