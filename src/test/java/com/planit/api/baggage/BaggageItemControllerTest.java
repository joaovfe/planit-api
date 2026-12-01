package com.planit.api.baggage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.planit.api.baggage.dtos.CreateBaggageItemDto;
import com.planit.api.models.BaggageItemModel;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

/** Testes de caracterização do {@link BaggageItemController}, chamando os métodos direto. */
@ExtendWith(MockitoExtension.class)
class BaggageItemControllerTest {

    @Mock private BaggageItemService baggageItemService;

    @InjectMocks private BaggageItemController controller;

    private static final CreateBaggageItemDto DTO = new CreateBaggageItemDto("n", "c", 1L, 2L, "d");

    @Test
    void createAnswersWithCreated() {
        BaggageItemModel saved = new BaggageItemModel(1L, null, "d");
        when(baggageItemService.createBaggageItem(DTO)).thenReturn(saved);

        ResponseEntity<BaggageItemModel> response = controller.createBaggageItem(DTO);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isSameAs(saved);
    }

    @Test
    void getAllReturnsTheList() {
        List<BaggageItemModel> items = List.of(new BaggageItemModel(1L, null, "d"));
        when(baggageItemService.getAllBaggageItems()).thenReturn(items);

        assertThat(controller.getAllBaggageItems()).isEqualTo(items);
    }

    @Test
    void getReturnsTheItem() {
        BaggageItemModel item = new BaggageItemModel(1L, null, "d");
        when(baggageItemService.getBaggageItem(1L)).thenReturn(item);

        assertThat(controller.getBaggageItem(1L).getBody()).isSameAs(item);
    }

    @Test
    void updateReturnsTheUpdatedItem() {
        BaggageItemModel item = new BaggageItemModel(1L, null, "d");
        when(baggageItemService.updateBaggageItem(1L, DTO)).thenReturn(item);

        assertThat(controller.updateBaggageItem(1L, DTO).getBody()).isSameAs(item);
    }

    @Test
    void deleteAnswersWithNoContent() {
        ResponseEntity<Void> response = controller.deleteBaggageItem(1L);

        verify(baggageItemService).deleteBaggageItem(1L);
        assertThat(response.getStatusCode().value()).isEqualTo(204);
    }
}
