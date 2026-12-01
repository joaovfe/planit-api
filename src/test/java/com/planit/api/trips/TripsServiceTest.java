package com.planit.api.trips;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.planit.api.GoogleAI.AiClient;
import com.planit.api.GoogleAI.TravelPromptFactory;
import com.planit.api.GoogleAI.dtos.TripSuggestionDto;
import com.planit.api.common.PageQuery;
import com.planit.api.common.ResourceNotFoundException;
import com.planit.api.models.BaggageItemModel;
import com.planit.api.models.ClimateModel;
import com.planit.api.models.CountryModel;
import com.planit.api.models.DestinationModel;
import com.planit.api.models.SeasonModel;
import com.planit.api.models.TripModel;
import com.planit.api.models.Users;
import com.planit.api.repositories.BaggageItemRepository;
import com.planit.api.repositories.DestinationRepository;
import com.planit.api.repositories.TripRepository;
import com.planit.api.repositories.UserRepository;
import com.planit.api.trips.dtos.CreateTripDto;
import com.planit.api.trips.dtos.TripListDto;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

/** Testes de caracterização do {@link TripsService}: fixam o comportamento atual. */
@ExtendWith(MockitoExtension.class)
class TripsServiceTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 7, 1, 8, 0);
    private static final LocalDateTime END = LocalDateTime.of(2026, 7, 15, 20, 0);

    @Mock private TripRepository tripRepository;
    @Mock private UserRepository usersRepository;
    @Mock private DestinationRepository destinationRepository;
    @Mock private BaggageItemRepository baggageItemRepository;
    @Mock private AiClient aiClient;
    @Spy private TravelPromptFactory promptFactory = new TravelPromptFactory();

    @InjectMocks private TripsService service;

    private static Users user(Long id) {
        return Users.builder().id(id).name("Ana").email("ana@planit.com").build();
    }

    @Test
    void createTripSavesNewDestinationTheTripAndEachBaggageItem() {
        Users owner = user(1L);
        DestinationModel newDestination =
                DestinationModel.builder().name("Paris").country("França").build();
        DestinationModel savedDestination = DestinationModel.builder().id(7L).name("Paris").build();
        when(destinationRepository.save(newDestination)).thenReturn(savedDestination);
        when(tripRepository.save(any(TripModel.class))).thenAnswer(call -> call.getArgument(0));
        CreateTripDto dto =
                new CreateTripDto(
                        "Férias",
                        owner,
                        newDestination,
                        List.of("Passaporte", "Protetor solar"),
                        START,
                        END,
                        List.of(owner));

        TripModel result = service.createTrip(dto);

        assertThat(result.getName()).isEqualTo("Férias");
        assertThat(result.getUser()).isSameAs(owner);
        assertThat(result.getDestination()).isSameAs(savedDestination);
        assertThat(result.getStartDate()).isEqualTo(START);
        assertThat(result.getEndDate()).isEqualTo(END);
        assertThat(result.getParticipants()).containsExactly(owner);
        assertThat(result.getCreatedAt()).isNotNull();

        ArgumentCaptor<BaggageItemModel> items = ArgumentCaptor.forClass(BaggageItemModel.class);
        verify(baggageItemRepository, times(2)).save(items.capture());
        assertThat(items.getAllValues())
                .extracting(BaggageItemModel::getDescription)
                .containsExactly("Passaporte", "Protetor solar");
        assertThat(items.getAllValues())
                .allSatisfy(item -> assertThat(item.getTrip()).isSameAs(result));
    }

    @Test
    void createTripSavesDestinationThenTripThenBaggageItems() {
        DestinationModel newDestination = DestinationModel.builder().name("Paris").build();
        when(destinationRepository.save(newDestination)).thenReturn(newDestination);
        when(tripRepository.save(any(TripModel.class))).thenAnswer(call -> call.getArgument(0));
        CreateTripDto dto =
                new CreateTripDto(
                        "Férias",
                        user(1L),
                        newDestination,
                        List.of("Passaporte"),
                        START,
                        END,
                        List.of());

        service.createTrip(dto);

        InOrder order = inOrder(destinationRepository, tripRepository, baggageItemRepository);
        order.verify(destinationRepository).save(newDestination);
        order.verify(tripRepository).save(any(TripModel.class));
        order.verify(baggageItemRepository).save(any(BaggageItemModel.class));
    }

    @Test
    void createTripKeepsAnExistingDestinationWithoutSavingIt() {
        Users owner = user(1L);
        DestinationModel existing = DestinationModel.builder().id(3L).name("Roma").build();
        when(tripRepository.save(any(TripModel.class))).thenAnswer(call -> call.getArgument(0));
        CreateTripDto dto =
                new CreateTripDto("Roma", owner, existing, List.of(), START, END, List.of());

        TripModel result = service.createTrip(dto);

        assertThat(result.getDestination()).isSameAs(existing);
        verifyNoInteractions(destinationRepository);
        verifyNoInteractions(baggageItemRepository);
    }

    @Test
    void listTripsWithSearchFiltersByNameAndConvertsSkipToPageNumber() {
        TripModel trip = TripModel.builder().id(1L).name("Rio").build();
        Page<TripModel> page = new PageImpl<>(List.of(trip));
        when(tripRepository.findByNameContainingIgnoreCase("rio", PageRequest.of(2, 10)))
                .thenReturn(page);

        List<TripModel> result = service.listTrips(new PageQuery("rio", 10, 20));

        assertThat(result).containsExactly(trip);
    }

    @Test
    void listTripsWithEmptySearchListsEverything() {
        TripModel trip = TripModel.builder().id(1L).name("Rio").build();
        when(tripRepository.findAll(PageRequest.of(0, 5)))
                .thenReturn(new PageImpl<>(List.of(trip)));

        assertThat(service.listTrips(new PageQuery("", 5, 0))).containsExactly(trip);
    }

    @Test
    void listTripsWithNullSearchListsEverything() {
        when(tripRepository.findAll(PageRequest.of(1, 5))).thenReturn(new PageImpl<>(List.of()));

        assertThat(service.listTrips(new PageQuery(null, 5, 5))).isEmpty();
    }

    @Test
    void getTripByIdBuildsTheDtoWithBaggageDescriptions() {
        Users owner = user(1L);
        DestinationModel destination = DestinationModel.builder().id(2L).name("Lisboa").build();
        TripModel trip =
                TripModel.builder()
                        .id(9L)
                        .name("Portugal")
                        .startDate(START)
                        .endDate(END)
                        .participants(List.of(owner))
                        .destination(destination)
                        .build();
        BaggageItemModel item = new BaggageItemModel(1L, trip, "Casaco");
        when(tripRepository.findById(9L)).thenReturn(Optional.of(trip));
        when(baggageItemRepository.findByTrip(trip)).thenReturn(List.of(item));

        TripListDto dto = service.getTripById(9L);

        assertThat(dto.id()).isEqualTo(9L);
        assertThat(dto.name()).isEqualTo("Portugal");
        assertThat(dto.startDate()).isEqualTo(START);
        assertThat(dto.endDate()).isEqualTo(END);
        assertThat(dto.baggageSuggestion()).containsExactly("Casaco");
        assertThat(dto.participants()).containsExactly(owner);
        assertThat(dto.destination()).isSameAs(destination);
    }

    /** Caracteriza o bug 7.1: {@code createdAt} recebe {@code endDate}. Não é corrigido aqui. */
    @Test
    void getTripByIdFillsCreatedAtWithTheEndDate() {
        TripModel trip = TripModel.builder().id(9L).startDate(START).endDate(END).build();
        when(tripRepository.findById(9L)).thenReturn(Optional.of(trip));
        when(baggageItemRepository.findByTrip(trip)).thenReturn(List.of());

        assertThat(service.getTripById(9L).createdAt()).isEqualTo(END);
    }

    @Test
    void getTripByIdThrowsWhenTheTripDoesNotExist() {
        when(tripRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getTripById(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Viagem não encontrada");
    }

    @Test
    void updateTripCopiesTheFieldsAndSyncsTheBaggageItems() {
        TripModel trip = TripModel.builder().id(5L).name("Antigo").build();
        BaggageItemModel keep = new BaggageItemModel(1L, trip, "Passaporte");
        BaggageItemModel drop = new BaggageItemModel(2L, trip, "Guarda-chuva");
        trip.setBaggageItems(new ArrayList<>(List.of(keep, drop)));
        Users newOwner = user(2L);
        DestinationModel newDestination = DestinationModel.builder().id(8L).name("Tóquio").build();
        CreateTripDto dto =
                new CreateTripDto(
                        "Novo nome",
                        newOwner,
                        newDestination,
                        List.of("Passaporte", "Câmera"),
                        START,
                        END,
                        List.of(newOwner));
        when(tripRepository.findById(5L)).thenReturn(Optional.of(trip));

        service.updateTrip(5L, dto);

        assertThat(trip.getName()).isEqualTo("Novo nome");
        assertThat(trip.getUser()).isSameAs(newOwner);
        assertThat(trip.getDestination()).isSameAs(newDestination);
        assertThat(trip.getStartDate()).isEqualTo(START);
        assertThat(trip.getEndDate()).isEqualTo(END);
        assertThat(trip.getParticipants()).containsExactly(newOwner);
        assertThat(trip.getBaggageItems()).hasSize(2);
        assertThat(trip.getBaggageItems().get(0)).isSameAs(keep);
        assertThat(trip.getBaggageItems().get(1).getId()).isNull();
        assertThat(trip.getBaggageItems().get(1).getDescription()).isEqualTo("Câmera");
        verify(baggageItemRepository).deleteAll(List.of(drop));
        verify(tripRepository).save(trip);
    }

    @Test
    void updateTripThrowsWhenTheTripDoesNotExist() {
        CreateTripDto dto = new CreateTripDto("x", null, null, List.of(), START, END, List.of());
        when(tripRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateTrip(404L, dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Viagem não encontrada");
    }

    @Test
    void deleteTripRemovesTheTrip() {
        TripModel trip = TripModel.builder().id(1L).build();
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));

        service.deleteTrip(1L);

        verify(tripRepository).delete(trip);
    }

    @Test
    void deleteTripThrowsWhenTheTripDoesNotExist() {
        when(tripRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteTrip(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Viagem não encontrada");
    }

    @Test
    void generateSuggestionSendsThePromptBuiltFromThePreferencesAndReturnsTheAnswer() {
        Users user =
                Users.builder()
                        .email("ana@planit.com")
                        .countryDesired(CountryModel.builder().name("Itália").build())
                        .climatePreference(ClimateModel.builder().name("quente").build())
                        .seasonPreference(SeasonModel.builder().name("verão").build())
                        .build();
        when(usersRepository.findByEmail("ana@planit.com")).thenReturn(Optional.of(user));
        when(destinationRepository.findAll())
                .thenReturn(
                        List.of(
                                DestinationModel.builder().name("Paris").country("França").build(),
                                DestinationModel.builder().name("Roma").country("Itália").build()));
        when(aiClient.sendPrompt(anyString())).thenReturn("Visite Roma!");

        TripSuggestionDto result = service.generateSuggestion("ana@planit.com");

        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(aiClient).sendPrompt(prompt.capture());
        assertThat(prompt.getValue())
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
        assertThat(result.getMessage()).isEqualTo("Visite Roma!");
    }

    @Test
    void generateSuggestionThrowsNotFoundWhenTheUserDoesNotExist() {
        when(usersRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.generateSuggestion("x@x.com"))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        e -> {
                            assertThat(e.getStatusCode().value()).isEqualTo(404);
                            assertThat(e.getReason()).isEqualTo("Usuário não encontrado");
                        });
        verifyNoInteractions(aiClient);
    }
}
