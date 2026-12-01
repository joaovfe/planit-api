package com.planit.api.destination;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.planit.api.common.ResourceNotFoundException;
import com.planit.api.destination.dtos.CreateDestinationDto;
import com.planit.api.destination.dtos.DestinationDto;
import com.planit.api.destination.dtos.DestinationRankingDto;
import com.planit.api.enums.EVisualizationType;
import com.planit.api.models.DestinationFavoriteModel;
import com.planit.api.models.DestinationModel;
import com.planit.api.models.DestinationTypeModel;
import com.planit.api.models.Users;
import com.planit.api.repositories.DestinationFavoriteRepository;
import com.planit.api.repositories.DestinationRepository;
import com.planit.api.repositories.DestinationRepository.DestinationRankingProjection;
import com.planit.api.repositories.DestinationTypeRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Testes de caracterização do {@link DestinationService}: fixam o comportamento atual. */
@ExtendWith(MockitoExtension.class)
class DestinationServiceTest {

    @Mock private DestinationRepository destinationRepository;
    @Mock private DestinationTypeRepository typeRepository;
    @Mock private DestinationFavoriteRepository favoriteRepository;

    @InjectMocks private DestinationService service;

    private static DestinationModel destination(Long id, Integer views, Integer favorites) {
        return DestinationModel.builder()
                .id(id)
                .name("Lisboa")
                .viewCount(views)
                .favoriteCount(favorites)
                .build();
    }

    private static Users user(Long id) {
        return Users.builder().id(id).build();
    }

    @Test
    void listDestinationsMapsEachDestinationToItsDto() {
        DestinationTypeModel type = DestinationTypeModel.builder().id(1).name("Praia").build();
        DestinationModel lisboa =
                DestinationModel.builder()
                        .id(1L)
                        .name("Lisboa")
                        .description("Capital")
                        .type(type)
                        .build();
        when(destinationRepository.findAll()).thenReturn(List.of(lisboa));

        List<DestinationDto> result = service.listDestinations();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).name()).isEqualTo("Lisboa");
        assertThat(result.get(0).description()).isEqualTo("Capital");
        assertThat(result.get(0).type()).isSameAs(type);
    }

    @Test
    void createDestinationSavesTheDestinationWithTheLoadedType() {
        DestinationTypeModel type = DestinationTypeModel.builder().id(1).name("Praia").build();
        when(typeRepository.findById(1L)).thenReturn(Optional.of(type));
        when(destinationRepository.save(any(DestinationModel.class))).then(returnsFirstArg());

        DestinationModel result =
                service.createDestination(
                        new CreateDestinationDto("Lisboa", "Capital", 1L, 2L, 3L));

        assertThat(result.getName()).isEqualTo("Lisboa");
        assertThat(result.getDescription()).isEqualTo("Capital");
        assertThat(result.getType()).isSameAs(type);
    }

    @Test
    void createDestinationThrowsWhenTheTypeDoesNotExist() {
        when(typeRepository.findById(9L)).thenReturn(Optional.empty());
        CreateDestinationDto dto = new CreateDestinationDto("Lisboa", "Capital", 9L, null, null);

        assertThatThrownBy(() -> service.createDestination(dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Tipo não encontrado");
    }

    @Test
    void updateDestinationChangesNameAndDescription() {
        DestinationModel model = destination(1L, 0, 0);
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));

        service.updateDestination(1L, new CreateDestinationDto("Porto", "Norte", 1L, null, null));

        assertThat(model.getName()).isEqualTo("Porto");
        assertThat(model.getDescription()).isEqualTo("Norte");
        verify(destinationRepository).save(model);
    }

    @Test
    void updateDestinationThrowsWhenTheDestinationDoesNotExist() {
        when(destinationRepository.findById(404L)).thenReturn(Optional.empty());
        CreateDestinationDto dto = new CreateDestinationDto("x", "y", 1L, null, null);

        assertThatThrownBy(() -> service.updateDestination(404L, dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Destino não encontrado");
    }

    @Test
    void deleteDestinationRemovesTheDestination() {
        DestinationModel model = destination(1L, 0, 0);
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));

        service.deleteDestination(1L);

        verify(destinationRepository).delete(model);
    }

    /**
     * Caracteriza o bug 7.1: a mensagem diz "Viagem" ao excluir um destino. Não é corrigido aqui.
     */
    @Test
    void deleteDestinationThrowsWithTheTripMessageWhenMissing() {
        when(destinationRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteDestination(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Viagem não encontrada");
    }

    @Test
    void getDestinationByIdReturnsTheDestination() {
        DestinationModel model = destination(1L, 0, 0);
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));

        assertThat(service.getDestinationById(1L)).isSameAs(model);
    }

    @Test
    void getDestinationByIdThrowsWhenMissing() {
        when(destinationRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getDestinationById(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Destino não encontrado");
    }

    @Test
    void getDestinationAndIncrementViewStartsTheCounterAtOneWhenNull() {
        DestinationModel model = destination(1L, null, null);
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));
        when(destinationRepository.save(model)).thenReturn(model);

        DestinationModel result = service.getDestinationAndIncrementView(1L);

        assertThat(result.getViewCount()).isEqualTo(1);
    }

    @Test
    void getDestinationAndIncrementViewAddsOneToTheCounter() {
        DestinationModel model = destination(1L, 5, 0);
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));
        when(destinationRepository.save(model)).thenReturn(model);

        assertThat(service.getDestinationAndIncrementView(1L).getViewCount()).isEqualTo(6);
    }

    @Test
    void favoriteSavesTheFavoriteAndStartsTheCounterAtOneWhenNull() {
        Users user = user(1L);
        DestinationModel model = destination(1L, 0, null);
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));
        when(favoriteRepository.existsByUserAndDestination(user, model)).thenReturn(false);

        String message = service.favorite(1L, user);

        assertThat(message).isEqualTo("Destino favoritado com sucesso!");
        ArgumentCaptor<DestinationFavoriteModel> saved =
                ArgumentCaptor.forClass(DestinationFavoriteModel.class);
        verify(favoriteRepository).save(saved.capture());
        assertThat(saved.getValue().getUser()).isSameAs(user);
        assertThat(saved.getValue().getDestination()).isSameAs(model);
        assertThat(model.getFavoriteCount()).isEqualTo(1);
        verify(destinationRepository).save(model);
    }

    @Test
    void favoriteAddsOneToAnExistingCounter() {
        Users user = user(1L);
        DestinationModel model = destination(1L, 0, 2);
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));
        when(favoriteRepository.existsByUserAndDestination(user, model)).thenReturn(false);

        service.favorite(1L, user);

        assertThat(model.getFavoriteCount()).isEqualTo(3);
    }

    @Test
    void favoriteDoesNothingWhenAlreadyFavorited() {
        Users user = user(1L);
        DestinationModel model = destination(1L, 0, 2);
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));
        when(favoriteRepository.existsByUserAndDestination(user, model)).thenReturn(true);

        String message = service.favorite(1L, user);

        assertThat(message).isEqualTo("Este destino já está favoritado.");
        assertThat(model.getFavoriteCount()).isEqualTo(2);
        verify(favoriteRepository, never()).save(any());
        verify(destinationRepository, never()).save(any());
    }

    @Test
    void favoriteThrowsWhenTheDestinationDoesNotExist() {
        Users user = user(1L);
        when(destinationRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.favorite(404L, user))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Destino não encontrado");
    }

    @Test
    void unfavoriteDeletesTheFavoriteAndDecrementsTheCounter() {
        Users user = user(1L);
        DestinationModel model = destination(1L, 0, 3);
        DestinationFavoriteModel favorite =
                DestinationFavoriteModel.builder().user(user).destination(model).build();
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));
        when(favoriteRepository.findByUserAndDestination(user, model))
                .thenReturn(Optional.of(favorite));

        String message = service.unfavorite(1L, user);

        assertThat(message).isEqualTo("Destino removido dos favoritos com sucesso!");
        assertThat(model.getFavoriteCount()).isEqualTo(2);
        verify(favoriteRepository).delete(favorite);
        verify(destinationRepository).save(model);
    }

    @Test
    void unfavoriteNeverLetsTheCounterGoBelowZero() {
        Users user = user(1L);
        DestinationModel model = destination(1L, 0, null);
        DestinationFavoriteModel favorite =
                DestinationFavoriteModel.builder().user(user).destination(model).build();
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));
        when(favoriteRepository.findByUserAndDestination(user, model))
                .thenReturn(Optional.of(favorite));

        service.unfavorite(1L, user);

        assertThat(model.getFavoriteCount()).isZero();
    }

    @Test
    void unfavoriteReportsWhenTheUserHasNotFavoritedTheDestination() {
        Users user = user(1L);
        DestinationModel model = destination(1L, 0, 3);
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));
        when(favoriteRepository.findByUserAndDestination(user, model)).thenReturn(Optional.empty());

        String message = service.unfavorite(1L, user);

        assertThat(message).isEqualTo("Este destino não está favoritado por este usuário.");
        verify(favoriteRepository, never()).delete(any());
    }

    @Test
    void unfavoriteRejectsAFavoriteOwnedByAnotherUser() {
        Users user = user(1L);
        DestinationModel model = destination(1L, 0, 3);
        DestinationFavoriteModel foreign =
                DestinationFavoriteModel.builder().user(user(2L)).destination(model).build();
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(model));
        when(favoriteRepository.findByUserAndDestination(user, model))
                .thenReturn(Optional.of(foreign));

        assertThatThrownBy(() -> service.unfavorite(1L, user))
                .isInstanceOf(SecurityException.class)
                .hasMessage("Você não pode desfavoritar um destino favoritado por outro usuário.");
        verify(favoriteRepository, never()).delete(any());
    }

    private static DestinationRankingProjection projection() {
        DestinationRankingProjection projection = mock(DestinationRankingProjection.class);
        when(projection.getId()).thenReturn(1L);
        when(projection.getName()).thenReturn("Lisboa");
        when(projection.getCountry()).thenReturn("Portugal");
        when(projection.getDescription()).thenReturn("Capital");
        when(projection.getViewCount()).thenReturn(10);
        when(projection.getFavoriteCount()).thenReturn(4);
        when(projection.getRanking()).thenReturn(1);
        return projection;
    }

    @Test
    void rankingByFavoriteUsesTheFavoriteQueryAndMapsTheProjection() {
        DestinationRankingProjection projection = projection();
        when(destinationRepository.findAllWithFavoriteCountRanking())
                .thenReturn(List.of(projection));

        List<DestinationRankingDto> result =
                service.getDestinationsByRanking(EVisualizationType.FAVORITE);

        assertThat(result)
                .containsExactly(
                        new DestinationRankingDto(1L, "Lisboa", "Portugal", "Capital", 10, 4, 1));
        verify(destinationRepository, never()).findAllWithViewCountRanking();
    }

    @Test
    void rankingByViewUsesTheViewQuery() {
        DestinationRankingProjection projection = projection();
        when(destinationRepository.findAllWithViewCountRanking()).thenReturn(List.of(projection));

        assertThat(service.getDestinationsByRanking(EVisualizationType.VIEW)).hasSize(1);
    }

    @Test
    void rankingWithoutTypeFallsBackToTheViewQuery() {
        when(destinationRepository.findAllWithViewCountRanking()).thenReturn(List.of());

        assertThat(service.getDestinationsByRanking(null)).isEmpty();
        verify(destinationRepository, never()).findAllWithFavoriteCountRanking();
    }
}
