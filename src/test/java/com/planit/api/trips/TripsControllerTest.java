package com.planit.api.trips;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.planit.api.GoogleAI.dtos.TripSuggestionDto;
import com.planit.api.baggage.BaggageItemService;
import com.planit.api.baggage.dtos.BaggageItemDto;
import com.planit.api.common.PageQuery;
import com.planit.api.models.TripModel;
import com.planit.api.trips.dtos.CreateTripDto;
import com.planit.api.trips.dtos.TripListDto;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;

/** Testes de caracterização do {@link TripsController}, chamando os métodos direto. */
@ExtendWith(MockitoExtension.class)
class TripsControllerTest {

    @Mock private TripsService tripService;
    @Mock private BaggageItemService baggageItemService;

    @InjectMocks private TripsController controller;

    private static CreateTripDto dto() {
        return new CreateTripDto("Viagem", null, null, List.of(), null, null, List.of());
    }

    @Test
    void createDelegatesToTheServiceAndAnswersWithTheSuccessMessage() {
        CreateTripDto dto = dto();

        ResponseEntity<?> response = controller.create(dto);

        verify(tripService).createTrip(dto);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo("Viagem criada com sucesso");
    }

    /** Caracteriza o bug 7.1: {@code total} é o tamanho da página. Não é corrigido aqui. */
    @Test
    void listReturnsTheDataWithTotalAndPagesBasedOnThePageSize() {
        List<TripModel> trips = List.of(new TripModel(), new TripModel(), new TripModel());
        when(tripService.listTrips(new PageQuery("rio", 2, 0))).thenReturn(trips);

        Map<String, Object> response = controller.list("rio", 2, 0);

        assertThat(response.get("data")).isEqualTo(trips);
        assertThat(response.get("total")).isEqualTo(3L);
        assertThat(response.get("pages")).isEqualTo(2);
    }

    @Test
    void getByIdReturnsTheTripDto() {
        TripListDto trip =
                new TripListDto(
                        1L, "Viagem", null, null, List.of(), List.of(), LocalDateTime.now(), null);
        when(tripService.getTripById(1L)).thenReturn(trip);

        ResponseEntity<TripListDto> response = controller.getById(1L);

        assertThat(response.getBody()).isSameAs(trip);
    }

    @Test
    void updateDelegatesToTheServiceAndAnswersWithTheSuccessMessage() {
        CreateTripDto dto = dto();

        ResponseEntity<String> response = controller.update(1L, dto);

        verify(tripService).updateTrip(1L, dto);
        assertThat(response.getBody()).isEqualTo("Viagem atualizada com sucesso");
    }

    @Test
    void deleteAnswersWithNoContent() {
        ResponseEntity<?> response = controller.delete(1L);

        verify(tripService).deleteTrip(1L);
        assertThat(response.getStatusCode().value()).isEqualTo(204);
    }

    @Test
    void suggestUsesTheUsernameOfThePrincipal() {
        UserDetails principal = mock(UserDetails.class);
        when(principal.getUsername()).thenReturn("ana@planit.com");
        TripSuggestionDto suggestion = new TripSuggestionDto("Vá a Roma");
        when(tripService.generateSuggestion("ana@planit.com")).thenReturn(suggestion);

        ResponseEntity<TripSuggestionDto> response = controller.suggest(principal);

        assertThat(response.getBody()).isSameAs(suggestion);
    }

    @Test
    void suggestItemsDelegatesToTheBaggageService() {
        BaggageItemDto items = new BaggageItemDto("- Mochila");
        when(baggageItemService.suggestBaggageItems(4L)).thenReturn(items);

        assertThat(controller.suggestItems(4L)).isSameAs(items);
    }
}
