package com.planit.api.baggage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.planit.api.GoogleAI.AiClient;
import com.planit.api.GoogleAI.TravelPromptFactory;
import com.planit.api.baggage.dtos.BaggageItemDto;
import com.planit.api.baggage.dtos.CreateBaggageItemDto;
import com.planit.api.common.ResourceNotFoundException;
import com.planit.api.models.BaggageItemModel;
import com.planit.api.models.DestinationModel;
import com.planit.api.models.DestinationTypeModel;
import com.planit.api.repositories.BaggageItemRepository;
import com.planit.api.repositories.ClimateRepository;
import com.planit.api.repositories.DestinationRepository;
import com.planit.api.repositories.SeasonRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

/** Testes de caracterização do {@link BaggageItemService}: fixam o comportamento atual. */
@ExtendWith(MockitoExtension.class)
class BaggageItemServiceTest {

    @Mock private BaggageItemRepository baggageItemRepository;
    @Mock private DestinationRepository destinationRepository;
    @Mock private ClimateRepository climateRepository;
    @Mock private SeasonRepository seasonRepository;
    @Mock private AiClient aiClient;
    @Spy private TravelPromptFactory promptFactory = new TravelPromptFactory();

    @InjectMocks private BaggageItemService service;

    private static CreateBaggageItemDto dto(String description) {
        return new CreateBaggageItemDto("nome", "categoria", 1L, 2L, description);
    }

    @Test
    void createBaggageItemSavesOnlyTheDescription() {
        when(baggageItemRepository.save(org.mockito.ArgumentMatchers.any(BaggageItemModel.class)))
                .thenAnswer(call -> call.getArgument(0));

        BaggageItemModel result = service.createBaggageItem(dto("Mochila"));

        ArgumentCaptor<BaggageItemModel> saved = ArgumentCaptor.forClass(BaggageItemModel.class);
        verify(baggageItemRepository).save(saved.capture());
        assertThat(saved.getValue().getDescription()).isEqualTo("Mochila");
        assertThat(saved.getValue().getId()).isNull();
        assertThat(result.getDescription()).isEqualTo("Mochila");
    }

    @Test
    void getAllBaggageItemsReturnsEverythingFromTheRepository() {
        BaggageItemModel item = new BaggageItemModel(1L, null, "Mochila");
        when(baggageItemRepository.findAll()).thenReturn(List.of(item));

        assertThat(service.getAllBaggageItems()).containsExactly(item);
    }

    @Test
    void getBaggageItemReturnsTheItem() {
        BaggageItemModel item = new BaggageItemModel(1L, null, "Mochila");
        when(baggageItemRepository.findById(1L)).thenReturn(Optional.of(item));

        assertThat(service.getBaggageItem(1L)).isSameAs(item);
    }

    @Test
    void getBaggageItemThrowsWhenMissing() {
        when(baggageItemRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getBaggageItem(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Item de bagagem não encontrado");
    }

    @Test
    void updateBaggageItemChangesTheDescription() {
        BaggageItemModel item = new BaggageItemModel(1L, null, "Velha");
        when(baggageItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(baggageItemRepository.save(item)).thenReturn(item);

        BaggageItemModel result = service.updateBaggageItem(1L, dto("Nova"));

        assertThat(result.getDescription()).isEqualTo("Nova");
    }

    @Test
    void updateBaggageItemThrowsWhenMissing() {
        CreateBaggageItemDto dto = dto("Nova");
        when(baggageItemRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateBaggageItem(404L, dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Item de bagagem não encontrado");
    }

    @Test
    void deleteBaggageItemRemovesTheItem() {
        BaggageItemModel item = new BaggageItemModel(1L, null, "Mochila");
        when(baggageItemRepository.findById(1L)).thenReturn(Optional.of(item));

        service.deleteBaggageItem(1L);

        verify(baggageItemRepository).delete(item);
    }

    @Test
    void deleteBaggageItemThrowsWhenMissing() {
        when(baggageItemRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteBaggageItem(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Item de bagagem não encontrado");
    }

    @Test
    void suggestBaggageItemsSendsThePromptAndWrapsTheAnswer() {
        DestinationTypeModel type = DestinationTypeModel.builder().id(1).name("Praia").build();
        DestinationModel destination =
                DestinationModel.builder().id(4L).name("Fortaleza").type(type).build();
        when(destinationRepository.findById(4L)).thenReturn(Optional.of(destination));
        when(aiClient.sendPrompt(anyString())).thenReturn("- Chapéu\n- Protetor solar");

        BaggageItemDto result = service.suggestBaggageItems(4L);

        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(aiClient).sendPrompt(prompt.capture());
        assertThat(prompt.getValue())
                .isEqualTo(
                        "Você é um assistente de viagens. Um usuário está se preparando para uma"
                                + " viagem para Fortaleza, do tipo "
                                + type
                                + ".\n"
                                + "Com base nisso, gere uma lista de até 7 itens essenciais que ele"
                                + " deve levar na bagagem. "
                                + "Seja objetivo e direto. Retorne apenas a lista, sem"
                                + " explicações.\n\n"
                                + "Exemplo de formato:\n"
                                + "- Mochila leve\n"
                                + "- Garrafa de água reutilizável\n"
                                + "- Jaqueta impermeável");
        assertThat(result.getDescription()).isEqualTo("- Chapéu\n- Protetor solar");
    }

    @Test
    void suggestBaggageItemsThrowsRuntimeExceptionWhenTheDestinationDoesNotExist() {
        when(destinationRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.suggestBaggageItems(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Tipo de destino não encontrado");
    }
}
