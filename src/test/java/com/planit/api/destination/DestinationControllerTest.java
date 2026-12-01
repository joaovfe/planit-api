package com.planit.api.destination;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.planit.api.destination.dtos.CreateDestinationDto;
import com.planit.api.destination.dtos.DestinationDto;
import com.planit.api.destination.dtos.DestinationRankingDto;
import com.planit.api.enums.EVisualizationType;
import com.planit.api.models.DestinationModel;
import com.planit.api.models.Users;
import com.planit.api.security.userdetailimp.UserDetailImpl;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

/** Testes de caracterização do {@link DestinationController}, chamando os métodos direto. */
@ExtendWith(MockitoExtension.class)
class DestinationControllerTest {

    @Mock private DestinationService destinationService;

    @InjectMocks private DestinationController controller;

    private static CreateDestinationDto dto() {
        return new CreateDestinationDto("Lisboa", "Capital", 1L, null, null);
    }

    @Test
    void listReturnsTheDestinations() {
        List<DestinationDto> destinations = List.of(new DestinationDto(1L, "Lisboa", "x", null));
        when(destinationService.listDestinations()).thenReturn(destinations);

        assertThat(controller.list().getBody()).isEqualTo(destinations);
    }

    @Test
    void updateAnswersWithTheSuccessMessage() {
        CreateDestinationDto dto = dto();

        ResponseEntity<?> response = controller.update(1L, dto);

        verify(destinationService).updateDestination(1L, dto);
        assertThat(response.getBody()).isEqualTo("Destino atualizado com sucesso");
    }

    @Test
    void getDestinationCountsTheView() {
        DestinationModel model = DestinationModel.builder().id(1L).build();
        when(destinationService.getDestinationAndIncrementView(1L)).thenReturn(model);

        assertThat(controller.getDestination(1L).getBody()).isSameAs(model);
    }

    @Test
    void rankingPassesTheVisualizationType() {
        List<DestinationRankingDto> ranking =
                List.of(new DestinationRankingDto(1L, "Lisboa", "Portugal", "x", 1, 2, 1));
        when(destinationService.getDestinationsByRanking(EVisualizationType.FAVORITE))
                .thenReturn(ranking);

        assertThat(controller.getDestinationsByRanking(EVisualizationType.FAVORITE).getBody())
                .isEqualTo(ranking);
    }

    @Test
    void createAnswersWithTheSuccessMessage() {
        CreateDestinationDto dto = dto();

        ResponseEntity<?> response = controller.create(dto);

        verify(destinationService).createDestination(dto);
        assertThat(response.getBody()).isEqualTo("Destino criado com sucesso");
    }

    @Test
    void deleteAnswersWithNoContent() {
        ResponseEntity<?> response = controller.delete(1L);

        verify(destinationService).deleteDestination(1L);
        assertThat(response.getStatusCode().value()).isEqualTo(204);
    }

    @Test
    void favoriteUsesTheAuthenticatedUser() {
        Users user = Users.builder().id(1L).build();
        when(destinationService.favorite(2L, user)).thenReturn("ok");

        assertThat(controller.favorite(2L, new UserDetailImpl(user)).getBody()).isEqualTo("ok");
    }

    @Test
    void unfavoriteUsesTheAuthenticatedUser() {
        Users user = Users.builder().id(1L).build();
        when(destinationService.unfavorite(2L, user)).thenReturn("removido");

        assertThat(controller.unfavorite(2L, new UserDetailImpl(user)).getBody())
                .isEqualTo("removido");
    }
}
